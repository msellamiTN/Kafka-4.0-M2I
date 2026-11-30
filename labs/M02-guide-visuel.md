# M02 — Laboratoire pas à pas : administration, réplication et diagnostic Kafka 4.0

> **Mission Retail :** administrer un topic, contrôler sa configuration et ses consumer groups, puis observer ce qui change lorsqu'un broker d'un cluster répliqué devient indisponible.
>
> **Durée indicative :** 3 h · **Niveau :** intermédiaire · **Mode :** autonome et guidé.

## Comment travailler

Pour chaque expérience : **comprendre → prédire → exécuter → observer → vérifier → expliquer**. Copiez une commande à la fois. Les sorties de ce guide sont des exemples de forme : les leaders, offsets, ISR, durées et identifiants réels dépendent de votre cluster.

## 0. Architecture et périmètre

M02 utilise deux environnements distincts :

| Environnement | Usage | Bootstrap depuis l'hôte | Bootstrap entre conteneurs |
|---|---|---|---|
| Compose principal | Administration simple, un broker | `localhost:9092` | `kafka:29092` |
| Compose M02 | Réplication et arrêt contrôlé d'un broker | `localhost:19092`, `:29092`, `:39092` | `kafka-1:9092`, `kafka-2:9092`, `kafka-3:9092` |

**Règle absolue :** dans les missions A à D, utilisez le Compose principal. Pour la mission E, utilisez exclusivement `labs/m02/docker-compose.yml`. Ne mélangez pas les commandes, les données ou les adresses des deux environnements. Le cluster M02 est un laboratoire local, pas une architecture de production.

### Architecture du cluster de réplication

```mermaid
flowchart TB
 subgraph C["Réseau Docker privé M02"]
  K1["kafka-1<br/>node.id=1<br/>broker + controller"]
  K2["kafka-2<br/>node.id=2<br/>broker + controller"]
  K3["kafka-3<br/>node.id=3<br/>broker + controller"]
  K1 <-->|"BROKER :9092"| K2
  K2 <-->|"BROKER :9092"| K3
  K1 <-->|"BROKER :9092"| K3
  K1 -. "quorum controller :9093" .- K2
  K2 -. "quorum controller :9093" .- K3
  K3 -. "quorum controller :9093" .- K1
 end
 H["Hôte / terminal"] -->|"localhost:19092"| K1
 H -->|"localhost:29092"| K2
 H -->|"localhost:39092"| K3
```

Les trois processus cumulent les rôles broker et controller. Cette topologie est volontairement pédagogique. Elle permet de visualiser une panne de broker, mais ne permet pas de généraliser à toutes les architectures de production.

### Vocabulaire opérationnel

| Terme | Définition pratique |
|---|---|
| RF | Nombre de réplicas configurés pour une partition |
| Leader | Réplica qui reçoit les lectures et écritures de la partition |
| Replica | Copie assignée d'une partition |
| ISR | Réplicas considérés suffisamment synchronisés |
| `acks=all` | Attend l'acquittement des réplicas actuellement dans l'ISR |
| `min.insync.replicas` | Seuil minimal d'ISR pour accepter les écritures concernées avec `acks=all` |
| Consumer lag | Écart observé entre position de fin et offset committé du groupe |

![Réplication et ISR](../assets/diagrams/replication-isr.svg)

---

## 1. Mission A — cycle de vie d'un topic

### 1.1 Démarrer le Compose principal

À la racine du dépôt :

```bash
docker compose up -d
docker compose ps
```

Kafka doit être sain. Vérifiez son API :

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server kafka:29092
```

**Si échec :**

```bash
docker compose logs --tail=100 kafka
docker compose ps -a
```

Ne passez pas à la création du topic tant que le broker n'est pas accessible.

### 1.2 Créer un topic jetable

Prédisez d'abord ce que signifient deux partitions et RF=1 sur un seul broker.

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka:29092 \
  --create --if-not-exists \
  --topic m02.admin.sandbox \
  --partitions 2 \
  --replication-factor 1
```

Inspectez le résultat :

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka:29092 \
  --describe --topic m02.admin.sandbox
```

**À observer :** deux partitions, RF=1, un réplica par partition et un ISR normalement composé de ce réplica lorsque le broker est sain.

### 1.3 Augmenter le nombre de partitions

Kafka permet d'augmenter le nombre de partitions d'un topic, pas de le réduire par cette commande.

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka:29092 \
  --alter --topic m02.admin.sandbox --partitions 4
```

Relisez la description :

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka:29092 \
  --describe --topic m02.admin.sandbox
```

**Interprétation :**
- les deux partitions existantes restent présentes ;
- deux nouvelles partitions sont ajoutées ;
- les anciens records ne sont pas redistribués ;
- le routage des nouveaux records par clé peut changer lorsque le nombre de partitions change.

**Piège métier :** augmenter le nombre de partitions n'est pas neutre pour les systèmes qui dépendent de la partition calculée pour une clé. Avant un changement en production, analysez l'impact sur l'ordre, les consommateurs et le partitionnement des données.

---

## 2. Mission B — configuration et rétention

### 2.1 Lire la configuration du topic

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-configs.sh \
  --bootstrap-server kafka:29092 \
  --entity-type topics \
  --entity-name m02.admin.sandbox \
  --describe
```

Une configuration spécifique au topic peut être absente. Dans ce cas, certaines valeurs sont héritées du broker ou des valeurs par défaut Kafka. Ne concluez pas qu'une propriété vaut zéro simplement parce qu'elle n'apparaît pas dans la liste des surcharges.

### 2.2 Ajouter temporairement une rétention de 24 heures

`retention.ms` est exprimé en millisecondes. 24 heures = 86 400 000 ms.

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-configs.sh \
  --bootstrap-server kafka:29092 \
  --entity-type topics \
  --entity-name m02.admin.sandbox \
  --alter --add-config retention.ms=86400000
```

Relisez la configuration :

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-configs.sh \
  --bootstrap-server kafka:29092 \
  --entity-type topics \
  --entity-name m02.admin.sandbox \
  --describe
```

Vous devez retrouver la surcharge `retention.ms=86400000`.

### 2.3 Retirer la surcharge

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-configs.sh \
  --bootstrap-server kafka:29092 \
  --entity-type topics \
  --entity-name m02.admin.sandbox \
  --alter --delete-config retention.ms
```

Vérifiez à nouveau. La surcharge du topic doit avoir disparu.

> **Important :** le nettoyage des segments est asynchrone. Modifier `retention.ms` ne signifie pas que les messages expirés disparaissent instantanément. Le nettoyage dépend notamment du cycle de suppression et des segments.

### 2.4 Distinguer les politiques

- `delete` : les segments devenus éligibles sont supprimés selon les règles de rétention.
- `compact` : Kafka conserve les dernières valeurs connues par clé au fil du processus de compaction.
- `delete,compact` : combine les deux politiques.

Ne confondez pas rétention et compaction. La compaction n'est pas une garantie de conservation de chaque événement historique.

---

## 3. Mission C — consumer groups et offsets

### 3.1 Produire des messages de test

Dans un premier terminal :

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-console-producer.sh \
  --bootstrap-server kafka:29092 \
  --topic m02.admin.sandbox <<'EOF'
audit-event-001
audit-event-002
audit-event-003
audit-event-004
EOF
```

Le topic existe déjà. Si vous obtenez une erreur de topic absent, revenez à la mission A.

### 3.2 Consommer avec un groupe nommé

Dans un autre terminal :

```bash
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server kafka:29092 \
  --topic m02.admin.sandbox \
  --group m02-audit \
  --from-beginning
```

Après lecture des messages, arrêtez avec **Ctrl+C**. L'arrêt du client peut prendre un court instant.

### 3.3 Lister et décrire les groupes

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-consumer-groups.sh \
  --bootstrap-server kafka:29092 --list
```

Puis :

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-consumer-groups.sh \
  --bootstrap-server kafka:29092 --describe --group m02-audit
```

Interprétez les colonnes :

- `CURRENT-OFFSET` : position committée du groupe pour la partition.
- `LOG-END-OFFSET` : position de fin connue du journal.
- `LAG` : écart entre la fin du journal et la position du groupe.

Le lag est une mesure à un instant donné. Un lag non nul ne prouve pas à lui seul que le broker est lent : le consommateur peut être arrêté, inactif, en retard ou en train de traiter.

**Si le groupe n'apparaît pas :** vérifiez que le consommateur a effectivement lu et committé des offsets. Un groupe sans offsets committés peut ne pas apparaître comme attendu.

---

## 4. Mission D — construire un diagnostic fondé sur des preuves

Un bon diagnostic sépare cinq éléments :

1. **Symptôme :** ce que l'utilisateur constate.
2. **Fait :** sortie de commande ou log horodaté.
3. **Hypothèse :** explication possible, non encore prouvée.
4. **Test discriminant :** vérification qui confirme ou écarte l'hypothèse.
5. **Action :** correction, puis contrôle après correction.

Collectez l'état des services :

```bash
docker compose ps
```

Collectez les logs récents :

```bash
docker compose logs --since=10m kafka
```

Vérifiez les API :

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server kafka:29092
```

**Exemple de raisonnement :**

- Symptôme : un client ne parvient pas à joindre Kafka.
- Fait : le conteneur est `running`, mais le client reçoit `Connection refused`.
- Hypothèse : le client utilise une adresse de listener incorrecte.
- Test : depuis l'hôte, tester `localhost:9092` ; depuis un conteneur, tester `kafka:29092`.
- Action : corriger le bootstrap server puis refaire le test API.

Ne redémarrez pas un broker avant d'avoir collecté les informations utiles, sauf nécessité opérationnelle clairement justifiée.

---

## 5. Mission E — déployer le cluster pédagogique à trois nœuds

> **Attention :** cette mission utilise un Compose indépendant. Ne lancez pas en parallèle le Compose principal et le Compose M02. Arrêtez d'abord le Compose principal afin de garder une séparation nette entre les environnements et éviter toute confusion de ports et de données.

### 5.1 Arrêter le Compose principal

À la racine du dépôt :

```bash
docker compose down
```

Cette commande arrête et supprime les conteneurs du Compose principal, mais conserve les volumes nommés.

### 5.2 Démarrer le Compose M02

```bash
docker compose -f labs/m02/docker-compose.yml config --quiet
docker compose -f labs/m02/docker-compose.yml up -d
docker compose -f labs/m02/docker-compose.yml ps
```

**Résultat attendu :** trois conteneurs `m02-kafka-1`, `m02-kafka-2`, `m02-kafka-3` démarrent. La première initialisation peut prendre un peu de temps.

En cas de problème :

```bash
docker compose -f labs/m02/docker-compose.yml logs --tail=100
docker compose -f labs/m02/docker-compose.yml ps -a
```

### 5.3 Vérifier le quorum KRaft

Depuis le conteneur kafka-1 :

```bash
docker exec m02-kafka-1 /opt/kafka/bin/kafka-metadata-quorum.sh \
  --bootstrap-server kafka-1:9092 describe --status
```

La commande expose l'état du quorum de métadonnées. Relevez les informations réellement retournées : leader, voters et état du quorum.

Vérifiez que le broker répond :

```bash
docker exec m02-kafka-1 /opt/kafka/bin/kafka-broker-api-versions.sh \
  --bootstrap-server kafka-1:9092
```

### 5.4 Vérifier les trois brokers

Depuis l'hôte, chaque port publié correspond à un listener HOST distinct :

```bash
docker exec m02-kafka-1 /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server localhost:19092
docker exec m02-kafka-1 /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server localhost:29092
docker exec m02-kafka-1 /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server localhost:39092
```

Ces commandes sont exécutées dans le conteneur kafka-1 : **ne les utilisez pas telles quelles**, car `localhost` y désigne kafka-1, pas l'hôte. Pour vérifier depuis l'hôte, utilisez un client Kafka installé sur l'hôte, ou vérifiez les trois services par :

```bash
docker compose -f labs/m02/docker-compose.yml ps
```

Et depuis le réseau Docker, exécutez chaque requête avec son DNS :

```bash
docker exec m02-kafka-1 /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server kafka-1:9092
docker exec m02-kafka-1 /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server kafka-2:9092
docker exec m02-kafka-1 /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server kafka-3:9092
```

**À retenir :** `localhost` dans un conteneur ne désigne pas votre VM. Les noms `kafka-1`, `kafka-2`, `kafka-3` sont résolus dans le réseau Compose.

---

## 6. Mission F — créer un topic répliqué

### 6.1 Prédire avant de créer

Le topic aura trois partitions, RF=3 et `min.insync.replicas=2`.

Prédisez :
- combien de réplicas seront assignés à chaque partition ;
- ce que représente ISR ;
- combien de réplicas ISR au minimum sont requis pour une écriture avec `acks=all`.

### 6.2 Créer le topic

```bash
docker exec m02-kafka-1 /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka-1:9092 \
  --create --if-not-exists \
  --topic m02.replication.lab \
  --partitions 3 \
  --replication-factor 3 \
  --config min.insync.replicas=2
```

### 6.3 Inspecter le placement

```bash
docker exec m02-kafka-1 /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka-1:9092 \
  --describe --topic m02.replication.lab
```

Pour chaque partition, identifiez :
- le leader ;
- la liste Replicas ;
- la liste Isr.

**Résultat attendu en situation nominale :** trois réplicas configurés par partition et, normalement, trois membres ISR. Les leaders et le placement exact ne doivent pas être codés en dur dans votre compte rendu.

---

## 7. Mission G — produire avec acks=all

### 7.1 Publier un événement de test

```bash
docker exec -i m02-kafka-1 /opt/kafka/bin/kafka-console-producer.sh \
  --bootstrap-server kafka-1:9092 \
  --topic m02.replication.lab \
  --producer-property acks=all <<'EOF'
replication-check-001
replication-check-002
replication-check-003
EOF
```

Inspectez les messages :

```bash
docker exec m02-kafka-1 /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server kafka-1:9092 \
  --topic m02.replication.lab \
  --from-beginning
```

Arrêtez le consommateur avec Ctrl+C.

**Interprétation :** `acks=all` demande l'acquittement de tous les réplicas qui sont actuellement dans l'ISR. `min.insync.replicas=2` impose un seuil minimal pour accepter ces écritures. Cela ne signifie pas que trois copies sont toujours synchronisées.

---

## 8. Mission H — arrêter un broker et observer l'ISR

### 8.1 Capturer l'état nominal

Avant la panne, sauvegardez la description du topic :

```bash
docker exec m02-kafka-1 /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka-1:9092 \
  --describe --topic m02.replication.lab
```

Notez les leaders, Replicas et ISR de chaque partition.

### 8.2 Arrêter kafka-3

```bash
docker compose -f labs/m02/docker-compose.yml stop kafka-3
docker compose -f labs/m02/docker-compose.yml ps
```

Le broker 3 est arrêté, mais son volume est conservé. N'arrêtez pas deux nœuds : les trois processus étant également contrôleurs, la perte de deux nœuds compromettrait le quorum de contrôleurs.

### 8.3 Observer le cluster dégradé

```bash
docker exec m02-kafka-1 /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka-1:9092 \
  --describe --topic m02.replication.lab
```

Observez :
- si les leaders sont toujours disponibles ;
- si les ISR ont diminué ;
- quelles partitions ont perdu un réplica ISR ;
- si les deux autres brokers restent accessibles.

Le résultat dépend du placement réel des réplicas et de l'état du cluster. Avec un seul broker arrêté, les partitions concernées peuvent conserver deux membres ISR, mais consignez les valeurs réellement observées.

### 8.4 Tester une écriture pendant la dégradation

Exécutez le producteur avec `acks=all` :

```bash
docker exec -i m02-kafka-1 /opt/kafka/bin/kafka-console-producer.sh \
  --bootstrap-server kafka-1:9092 \
  --topic m02.replication.lab \
  --producer-property acks=all <<'EOF'
degraded-state-check-001
EOF
```

Avec RF=3, min ISR=2 et un seul broker arrêté, l'écriture peut réussir si chaque partition concernée dispose encore du nombre minimal de réplicas ISR et si le leader/quorum sont disponibles. Ne supposez pas le succès : vérifiez la sortie et l'état du topic.

**Question :** si ISR tombe à 1, que devrait-il se passer pour une écriture avec `acks=all` et `min.insync.replicas=2` ? Expliquez pourquoi cette configuration refuse une écriture qui ne respecte plus le seuil.

---

## 9. Mission I — restaurer le broker

Redémarrez kafka-3 :

```bash
docker compose -f labs/m02/docker-compose.yml start kafka-3
docker compose -f labs/m02/docker-compose.yml ps
```

Réinspectez la réplication :

```bash
docker exec m02-kafka-1 /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka-1:9092 \
  --describe --topic m02.replication.lab
```

Le réplica peut nécessiter un temps de rattrapage avant de réintégrer l'ISR. Répétez l'inspection après un court délai et comparez les résultats. Ne déclarez pas le cluster restauré uniquement parce que le conteneur est `running` : vérifiez l'état réel de l'ISR.

### Chronologie à compléter

```mermaid
stateDiagram-v2
 [*] --> Healthy: 3 brokers / ISR nominal
 Healthy --> Degraded: arrêt kafka-3
 Degraded --> Recovering: démarrage kafka-3
 Recovering --> Healthy: réintégration ISR vérifiée
```

---

## 10. Défi — runbook d'une croissance anormale

Le topic `retail.orders` augmente rapidement en volume. Rédigez un runbook qui :

1. vérifie le volume, le débit entrant et le nombre de partitions ;
2. inspecte `retention.ms`, `retention.bytes` et `cleanup.policy` ;
3. distingue hausse du trafic métier, rétention longue et anomalie de nettoyage ;
4. estime les conséquences d'une réduction de rétention ;
5. propose une action réversible, un contrôle post-action et un plan de retour arrière.

**Indices gradués :**
- Indice 1 : ne commencez pas par supprimer des données ; quantifiez le phénomène.
- Indice 2 : comparez la configuration effective du topic et celle du broker.
- Indice 3 : utilisez `kafka-configs.sh`, `kafka-topics.sh --describe` et des logs horodatés.

---

## 11. Troubleshooting

| Symptôme | Vérification | Interprétation / action |
|---|---|---|
| RF=3 refusé dans le Compose principal | Nombre de brokers | Normal : Compose principal mono-broker ; utiliser le Compose M02 |
| Broker inaccessible depuis un conteneur | DNS et listener | Utiliser `kafka-1:9092`, pas `localhost` |
| Broker inaccessible depuis l'hôte | Ports publiés | Utiliser le client hôte et `localhost:19092/29092/39092` |
| ISR inférieur à RF | Describe topic et logs | Réplica en retard ou broker arrêté ; examiner avant toute action |
| Écriture refusée avec acks=all | ISR et min ISR | Vérifier que le nombre de membres ISR satisfait le seuil |
| Consumer group absent | `--list` et état du consommateur | Le groupe peut ne pas avoir d'offsets committés |
| Rétention ne supprime pas immédiatement | Configuration et logs | Nettoyage asynchrone ; examiner les segments et paramètres |
| Kafka-3 ne rejoint pas l'ISR | Logs de kafka-3 et état des volumes | Attendre le rattrapage, rechercher erreur de stockage ou réseau |

Diagnostic des logs M02 :

```bash
docker compose -f labs/m02/docker-compose.yml logs --tail=150 kafka-3
docker compose -f labs/m02/docker-compose.yml ps -a
```

---

## 12. Nettoyage — attention aux volumes

Après avoir sauvegardé les preuves, arrêtez le cluster M02 :

```bash
docker compose -f labs/m02/docker-compose.yml down
```

Cette commande supprime les conteneurs et le réseau mais conserve les volumes.

Pour réinitialiser complètement le laboratoire, uniquement après sauvegarde des preuves :

```bash
docker compose -f labs/m02/docker-compose.yml down -v
```

**WARNING :** `down -v` supprime les volumes M02 et donc les données du cluster. Ne l'exécutez pas si vous souhaitez conserver vos résultats.

Pour revenir à l'environnement principal :

```bash
docker compose up -d
docker compose ps
```

---

## 13. Validation et preuves à remettre

Exécutez le script de validation après avoir recréé le topic de réplication et restauré les trois brokers :

```bash
bash scripts/validate-m02.sh
echo $?
```

Le script vérifie les nœuds, le quorum, l'accès API et décrit le topic. Un code de retour 0 signifie que les commandes de contrôle ont réussi ; cela ne remplace pas l'interprétation humaine des valeurs ISR et des tests de panne.

Complétez [le journal apprenant M02](M02-journal.md) et joignez :

- [ ] Description de `m02.admin.sandbox` avant/après augmentation des partitions.
- [ ] Configuration avant, pendant et après la surcharge `retention.ms`.
- [ ] Sortie `consumer-groups --describe` avec offsets et lag.
- [ ] Faits, hypothèses et test discriminant du diagnostic.
- [ ] Quorum KRaft du cluster trois nœuds.
- [ ] Description du topic RF=3 avant panne, pendant panne et après restauration.
- [ ] Résultat de l'écriture avec `acks=all` en état nominal et dégradé.
- [ ] Explication de RF, leader, Replicas, ISR, `acks=all` et `min.insync.replicas`.
- [ ] Runbook de croissance de rétention et plan de rollback.
- [ ] Limites de la topologie combinée explicitement mentionnées.

### Auto-évaluation

Vous avez terminé M02 si vous pouvez expliquer la différence entre RF et ISR, l'effet de l'augmentation de partitions, le sens des offsets committés, les conditions d'une écriture `acks=all`, les observations faites pendant la panne et les limites de ce cluster pédagogique.

**Ne concluez jamais « haute disponibilité démontrée » sans préciser le scénario de panne réellement testé et les preuves collectées.**

## Références techniques

- [Apache Kafka 4.0 — KRaft](https://kafka.apache.org/40/operations/kraft/)
- [Apache Kafka 4.0 — Quickstart](https://kafka.apache.org/40/getting-started/quickstart/)
- [Apache Kafka Docker Image](https://hub.docker.com/r/apache/kafka/)
