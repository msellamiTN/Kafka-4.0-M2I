# M01 — Guide visuel : comprendre le journal Kafka et KRaft

> **Mission métier — Retail Real-Time Intelligence**  
> La marketplace doit transporter les événements de commandes. Les équipes veulent comprendre où les événements sont stockés, comment ils sont ordonnés et ce que KRaft contrôle.

**Durée :** 3 h · **Niveau :** intermédiaire · **Environnement :** Kafka 4.0.0, Docker Compose, Kafka UI, JupyterLab.

## Résultats d'apprentissage
- Distinguer topic, partition, record, clé, offset et segment.
- Expliquer le routage d'un record et la portée de l'ordre.
- Inspecter un topic et lire les métadonnées.
- Distinguer broker et controller KRaft.
- Expliquer les limites du laboratoire mono-broker.

## 1. Le trajet d'un événement
![Routage d'un record vers le journal Kafka](../assets/diagrams/m01-record-routing.svg)

Un topic est une abstraction logique. Ses partitions sont des journaux ordonnés indépendants. Un record est ajouté à la fin d'une partition et reçoit un offset dans cette partition.

> **À retenir — ordre :** Kafka garantit l'ordre à l'intérieur d'une partition. Il n'existe pas d'ordre total automatique entre les partitions.

**TIP — clé métier :** si les événements d'une même commande doivent rester dans la même partition, utilisez une clé stable telle que order_id. Une clé différente peut envoyer deux événements liés vers des partitions distinctes.

**THINK — avant d'exécuter :** si order-42 est produit trois fois avec la même clé, que prévoyez-vous ? Et si la clé est absente ?

## 2. Broker et contrôleur KRaft
![Responsabilités broker et contrôleur KRaft](../assets/diagrams/m01-kraft-roles.svg)

Kafka 4.0 utilise KRaft pour la gestion des métadonnées ; ZooKeeper n'est pas requis. Le rôle broker sert les données. Le rôle controller pilote les métadonnées et le quorum de contrôleurs. Dans le Compose pédagogique, le processus unique cumule les deux rôles.

> **WARNING — portée du lab :** le Compose de base est mono-broker. Il permet d'apprendre le modèle, les topics et les partitions, mais ne démontre ni réplication inter-brokers, ni tolérance à la panne, ni haute disponibilité.

## 3. Pré-vol
Depuis la racine du dépôt :

```bash
docker compose up -d
docker compose ps
docker compose exec kafka /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server kafka:29092
```

**Résultat attendu :** les services démarrent et la commande Kafka retourne les API du broker. En cas d'échec : docker compose logs kafka.

## 4. Expérience A — créer et inspecter un topic
**PREDICT :** combien de partitions après création ? Un offset commence-t-il à zéro pour tout le topic ou pour chaque partition ?

```bash
docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --create --if-not-exists --topic retail.orders --partitions 3 --replication-factor 1

docker compose exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --describe --topic retail.orders
```

Consignez le nombre de partitions, le leader et le facteur de réplication. RF=1 est cohérent avec le broker unique ; ce n'est pas une configuration HA.

## 5. Expérience B — produire et lire
Produisez trois événements avec une clé explicite :

```bash
docker compose exec -T kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server kafka:29092 --topic retail.orders --property parse.key=true --property key.separator=: <<'EOF'
order-42:created
order-42:paid
order-42:shipped
order-77:created
EOF
```

Lisez les records depuis le début :

```bash
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server kafka:29092 --topic retail.orders --from-beginning --property print.key=true --property print.partition=true --property print.offset=true
```

Arrêtez avec Ctrl+C après observation.

**OBSERVE :** les trois événements order-42 ont-ils la même partition ? Les offsets sont-ils croissants dans cette partition ? Ne déduisez pas une formule de partitionnement universelle : le comportement dépend du partitionneur client et de sa configuration.

## 6. Expérience C — inspecter KRaft
```bash
docker compose exec kafka /opt/kafka/bin/kafka-metadata-quorum.sh --bootstrap-server kafka:29092 describe --status
```

Relevez l'identifiant du cluster, le leader du quorum et les informations de contrôleur exposées par cette version. Le résultat décrit le quorum KRaft du laboratoire, pas une architecture multi-contrôleurs résiliente.

## 7. Expérience D — rétention
```bash
docker compose exec kafka /opt/kafka/bin/kafka-configs.sh --bootstrap-server kafka:29092 --entity-type topics --entity-name retail.orders --describe
```

Comparez :
- retention.ms : durée de conservation configurée ;
- retention.bytes : limite de taille par partition ;
- cleanup.policy=compact : conservation de la dernière valeur connue par clé selon la compaction.

**IMPORTANT :** ne confondez pas rétention temporelle/taille et compaction. Ne modifiez pas les paramètres sur un topic partagé ou contenant des données à conserver.

## 8. Défi autonome — concevoir les topics Retail
Concevez retail.payments et retail.inventory. Pour chacun, fournissez :
1. le nombre initial de partitions et la justification ;
2. la clé métier ;
3. la contrainte d'ordre ;
4. la politique de rétention envisagée ;
5. les hypothèses de débit et de croissance à mesurer avant production.

Ne choisissez pas un nombre de partitions « optimal » sans données : formulez une hypothèse et un protocole de mesure.

### Indices gradués
- **Indice 1 :** identifiez l'entité dont les événements doivent être ordonnés.
- **Indice 2 :** vérifiez si la clé reste stable entre les événements d'une même entité.
- **Indice 3 :** utilisez kafka-topics.sh --describe et inspectez les propriétés du producteur.

## 9. Troubleshooting
| Symptôme | Vérification | Cause probable / action |
|---|---|---|
| Connection to node -1 could not be established | docker compose ps, logs Kafka, listener | Broker indisponible ou mauvaise adresse ; dans Compose kafka:29092, depuis l'hôte localhost:9092 |
| Topic introuvable | kafka-topics.sh --list | Topic non créé ; vérifier le nom et le créer explicitement |
| RF supérieur au nombre de brokers | --describe | RF impossible dans ce lab ; RF=1 ou topologie multi-brokers |
| Pas de clé visible | options du console producer | parse.key=true et key.separator=: |
| Sortie difficile à lire | afficher partition et offset | Ajouter print.partition et print.offset |

## 10. Validation et preuves à remettre
- [ ] Sortie de docker compose ps et test API broker.
- [ ] Description du topic retail.orders.
- [ ] Sortie consommateur avec clé, partition et offset.
- [ ] Résultat de kafka-metadata-quorum.sh describe --status.
- [ ] Tableau prédiction / observation / explication.
- [ ] Décision argumentée sur les clés des topics payments et inventory.
- [ ] Limites du laboratoire mono-broker explicitement mentionnées.

## Note technique
Le partitionneur est côté producteur. Les offsets sont locaux à chaque partition. Les segments sont les fichiers physiques qui composent le journal d'une partition ; ils ne sont pas des offsets globaux.
