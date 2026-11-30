# M02 — Administration, exploitation et diagnostic Kafka 4.0

**Durée :** 3 h · **Mission :** administrer les topics Retail, contrôler la rétention, interpréter l'état des groupes et observer la réplication sur une topologie multi-brokers isolée du Compose de base.

## Objectifs opérationnels
À la fin du module, vous saurez :
- créer, décrire, modifier et supprimer un topic de test ;
- distinguer configuration par défaut du broker et configuration spécifique au topic ;
- inspecter les groupes et leurs offsets validés ;
- lire les logs d'un broker et identifier les listeners utilisés ;
- expliquer leader, replicas, ISR, RF, min.insync.replicas et acks=all ;
- conduire un diagnostic fondé sur des preuves sans confondre disponibilité et durabilité.

## Deux environnements — ne pas les mélanger

| Environnement | Usage | Bootstrap |
|---|---|---|
| Compose principal | Administration courante, mono-broker | kafka:29092 depuis les conteneurs |
| Compose M02 | Réplication et perte contrôlée d'un broker | localhost:19092 depuis l'hôte |

> **WARNING :** ne démarrez pas simultanément le Compose principal et le Compose M02 : les ports hôtes 19092/29092/39092 sont dédiés au lab multi-brokers, mais gardez les environnements isolés pour éviter toute confusion sur les données et les commandes. Le Compose M02 est un laboratoire local, pas une architecture de production.

## 1. Mission A — cycle de vie d'un topic

Dans le Compose principal, démarrez Kafka puis créez un topic jetable :

```bash
docker compose up -d
docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --create --if-not-exists --topic m02.admin.sandbox --partitions 2 --replication-factor 1
docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --describe --topic m02.admin.sandbox
```

**PREDICT :** que signifie RF=1 ici ? Que verrez-vous dans Replicas et Isr ?

Modifiez le nombre de partitions (augmentation seulement) :

```bash
docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --alter --topic m02.admin.sandbox --partitions 4
docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --describe --topic m02.admin.sandbox
```

**IMPORTANT :** l'augmentation du nombre de partitions peut changer le routage futur des clés. Elle ne redistribue pas automatiquement les anciens records entre partitions. Ne présentez pas l'augmentation comme une opération neutre pour l'ordre métier.

## 2. Mission B — configurations et rétention

Inspectez les configurations effectives :

```bash
docker compose exec kafka /opt/kafka/bin/kafka-configs.sh --bootstrap-server kafka:29092 --entity-type topics --entity-name m02.admin.sandbox --describe
```

Appliquez une configuration temporaire et explicite :

```bash
docker compose exec kafka /opt/kafka/bin/kafka-configs.sh --bootstrap-server kafka:29092 --entity-type topics --entity-name m02.admin.sandbox --alter --add-config retention.ms=86400000
```

Relisez la configuration, puis retirez la surcharge :

```bash
docker compose exec kafka /opt/kafka/bin/kafka-configs.sh --bootstrap-server kafka:29092 --entity-type topics --entity-name m02.admin.sandbox --describe
docker compose exec kafka /opt/kafka/bin/kafka-configs.sh --bootstrap-server kafka:29092 --entity-type topics --entity-name m02.admin.sandbox --alter --delete-config retention.ms
```

**NOTE :** les suppressions liées à la rétention sont asynchrones et dépendent du cycle de nettoyage et de la configuration des segments. Ne promettez pas une suppression immédiate à partir du seul changement de configuration.

## 3. Mission C — consumer groups et offsets

Créez un groupe en consommant un topic de test. Dans un terminal :

```bash
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server kafka:29092 --topic m02.admin.sandbox --group m02-audit --from-beginning
```

Arrêtez le consommateur avec Ctrl+C après lecture. Inspectez le groupe :

```bash
docker compose exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --list
docker compose exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --describe --group m02-audit
```

**THINK :** distinguez CURRENT-OFFSET, LOG-END-OFFSET et LAG. Un lag observé à un instant donné est un écart de positions, pas à lui seul une preuve de lenteur du broker.

## 4. Mission D — diagnostic d'un broker

Collectez les éléments avant de redémarrer :

```bash
docker compose ps
docker compose logs --since=10m kafka
docker compose exec kafka /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server kafka:29092
```

Dans votre runbook, séparez :
- **symptôme** : ce que l'utilisateur constate ;
- **fait** : sortie de commande ou log horodaté ;
- **hypothèse** : explication possible ;
- **test discriminant** : commande qui confirme ou écarte l'hypothèse ;
- **action** : correction et validation après correction.

## 5. Mission E — topologie KRaft à trois nœuds

Cette extension utilise trois nœuds Kafka en mode combiné broker/controller, avec un quorum statique de trois voters. C'est une topologie pédagogique réduite : elle permet d'observer la réplication et un arrêt de broker, mais ne constitue pas une recommandation de déploiement de production.

Démarrez le cluster dédié :

```bash
docker compose -f labs/m02/docker-compose.yml up -d
docker compose -f labs/m02/docker-compose.yml ps
```

Vérifiez le quorum et les brokers accessibles :

```bash
docker exec m02-kafka-1 /opt/kafka/bin/kafka-metadata-quorum.sh --bootstrap-server kafka-1:9092 describe --status
docker exec m02-kafka-1 /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server kafka-1:9092
```

Créez un topic RF=3 :

```bash
docker exec m02-kafka-1 /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka-1:9092 --create --if-not-exists --topic m02.replication.lab --partitions 3 --replication-factor 3 --config min.insync.replicas=2
docker exec m02-kafka-1 /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka-1:9092 --describe --topic m02.replication.lab
```

**PREDICT :** chaque partition doit-elle avoir trois réplicas ? Quelle différence entre Replicas et Isr ?

Produisez un événement avec le producteur console configuré pour demander l'acquittement de tous les réplicas ISR :

```bash
docker exec -i m02-kafka-1 /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server kafka-1:9092 --topic m02.replication.lab --producer-property acks=all <<'EOF'
replication-check-001
EOF
```

Inspectez ensuite le topic, arrêtez un broker et observez l'élection éventuelle d'un nouveau leader et la composition de l'ISR :

```bash
docker compose -f labs/m02/docker-compose.yml stop kafka-3
docker exec m02-kafka-1 /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka-1:9092 --describe --topic m02.replication.lab
```

Avec RF=3, min ISR=2 et un seul broker arrêté, le topic peut conserver deux réplicas ISR. Le cluster perd de la redondance, même si les écritures peuvent encore réussir avec acks=all tant que les conditions de min ISR sont satisfaites.

Redémarrez le broker et attendez le retour à l'état nominal :

```bash
docker compose -f labs/m02/docker-compose.yml start kafka-3
docker exec m02-kafka-1 /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka-1:9092 --describe --topic m02.replication.lab
```

> **Limite de preuve :** les trois nœuds étant en mode combiné, arrêter deux nœuds affecterait aussi le quorum de contrôleurs. Ce laboratoire ne doit donc pas être utilisé pour généraliser des garanties de panne au-delà du scénario effectivement testé.

## 6. Illustration — réplication et ISR

![Réplication et ISR](../assets/diagrams/replication-isr.svg)

- **RF (replication factor)** : nombre de réplicas configurés pour une partition.
- **Leader** : réplica qui traite les lectures/écritures de la partition.
- **ISR** : réplicas considérés suffisamment synchronisés pour participer aux garanties d'acquittement.
- **acks=all** : le producteur attend l'acquittement de tous les réplicas actuellement dans l'ISR.
- **min.insync.replicas** : seuil minimal d'ISR requis pour accepter une écriture avec acks=all.

## 7. Défi — runbook d'une croissance anormale

Le topic `retail.orders` augmente rapidement en volume. Rédigez un runbook qui :
1. vérifie le volume, le débit entrant et le nombre de partitions ;
2. inspecte retention.ms, retention.bytes et cleanup.policy ;
3. distingue hausse du débit métier, rétention longue et anomalie de nettoyage ;
4. estime les conséquences d'une réduction de rétention ;
5. propose une action réversible, un contrôle post-action et un plan de retour arrière.

### Indices gradués
- **Indice 1 :** ne commencez pas par supprimer des données ; quantifiez le phénomène.
- **Indice 2 :** comparez configuration effective du topic et configuration broker.
- **Indice 3 :** utilisez kafka-configs.sh, kafka-topics.sh --describe et les logs horodatés.

## 8. Troubleshooting

| Symptôme | Vérification | Interprétation / action |
|---|---|---|
| RF=3 refusé sur Compose principal | Nombre de brokers | Normal : le Compose principal est mono-broker ; utiliser le Compose M02 |
| Broker inaccessible depuis un conteneur | Listener et DNS | Utiliser kafka-1:9092 dans le réseau Compose, pas localhost |
| Broker inaccessible depuis l'hôte | Ports publiés | Utiliser localhost:19092, localhost:29092 ou localhost:39092 |
| ISR inférieur à RF | Describe topic, logs | Réplica en retard ou broker arrêté ; examiner avant toute action |
| Consumer group absent | --list et état du consommateur | Le groupe peut ne pas exister sans offsets commités |
| Rétention ne supprime pas immédiatement | Config effective et logs | Nettoyage asynchrone ; vérifier segments et paramètres |

## 9. Nettoyage

Après collecte des preuves :

```bash
docker compose -f labs/m02/docker-compose.yml down
```

Cette commande conserve les volumes. Pour réinitialiser complètement le lab, et uniquement après avoir sauvegardé les preuves :

```bash
docker compose -f labs/m02/docker-compose.yml down -v
```

**WARNING :** `down -v` supprime les volumes et donc les données du cluster M02.

## 10. Preuves à remettre
- [ ] Topic sandbox décrit avant et après augmentation des partitions.
- [ ] Configuration effective avant, pendant et après la surcharge.
- [ ] Sortie consumer-groups avec offsets et lag.
- [ ] Extrait de logs avec diagnostic faits/hypothèses.
- [ ] Description du topic RF=3 avant et après arrêt d'un broker.
- [ ] Explication de acks=all, ISR et min.insync.replicas.
- [ ] Runbook de croissance de rétention et plan de rollback.
- [ ] Limites de la topologie combinée explicitement mentionnées.

## Références
- [Documentation Apache Kafka 4.0 — KRaft](https://kafka.apache.org/40/operations/kraft/)
- [Documentation Apache Kafka 4.0 — Docker Quick Start](https://kafka.apache.org/40/getting-started/quickstart/)
- [Apache Kafka Docker Image](https://hub.docker.com/r/apache/kafka/)
