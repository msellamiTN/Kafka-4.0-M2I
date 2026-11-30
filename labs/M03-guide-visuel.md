# M03 — Producteurs Kafka avec Python

> Mission Retail : publier des événements de commande traçables, ordonnés par commande et livrés selon un niveau de garantie explicite.

![Cycle producteur](../assets/diagrams/producer-acks.svg)

## Objectifs
Construire un événement stable ; choisir une clé ; expliquer `acks`, idempotence, retries, batching et compression ; exploiter callbacks ; mesurer le débit sans confondre débit applicatif et latence de confirmation.

## 1. Préparer
```bash
docker compose up -d --build
docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --create --if-not-exists --topic retail.orders --partitions 3 --replication-factor 1
export KAFKA_BOOTSTRAP_SERVERS=localhost:9092
python -m pip install -r requirements.txt
python src/producers/orders_producer.py
```
Depuis l'hôte : `localhost:9092`. Depuis un conteneur : `kafka:29092`. Le broker de base est mono-nœud, RF=1 ne démontre pas la tolérance aux pannes.

## 2. Prédire avant d'exécuter
- Deux événements avec la même clé vont-ils dans la même partition ?
- Une clé différente garantit-elle une partition différente ?
- `acks=all` sur un broker équivaut-il à trois copies ?
- Le callback signifie-t-il que le consommateur a traité l'événement ?

## 3. Observer le producteur
Le code de référence utilise `confluent-kafka`, clé `order_id`, `acks=all`, idempotence et LZ4. `poll` sert les callbacks ; `flush` attend les livraisons en attente. Inspectez succès, erreurs, partition et offset dans Kafka UI.

![Routage par clé](../assets/diagrams/m01-record-routing.svg)

La clé est un choix métier : `order_id` favorise l'ordre par commande ; `customer_id` l'ordre par client, au prix possible d'une partition chaude. L'ordre est garanti dans une partition, pas globalement. Ajouter des partitions peut changer le routage futur des clés.

## 4. Garanties
| Paramètre | Sens | Limite |
|---|---|---|
| `acks=0` | Pas d'attente d'accusé broker | Pas de confirmation broker |
| `acks=1` | Accusé du leader | Risque si le leader tombe avant réplication |
| `acks=all` | Attente des ISR courants | Dépend de RF, ISR et `min.insync.replicas` |
| idempotence | Protège contre certains doublons de retry producteur | Pas d'unicité métier |

Sur M02, observez RF=3 et `min.insync.replicas=2`. Si ISR passe sous le seuil, `acks=all` peut refuser l'écriture. Sur le Compose mono-broker, cette expérience n'a pas la même portée.

## 5. Batching et compression
`batch.size` est une cible par partition ; `linger.ms` ajoute une attente pour regrouper ; `compression.type` (lz4/zstd/gzip/none selon client) échange CPU contre réseau. Changez un paramètre à la fois. Même volume, payload, cluster, charge, échauffement et plusieurs répétitions. Publiez médiane et dispersion, jamais un chiffre sans décrire l'environnement.

## 6. Atelier 10 000 commandes
Augmentez le volume, comptez succès/erreurs dans le callback, mesurez temps total et débit confirmé, comparez `linger.ms=0` et valeur non nulle puis none/LZ4. Justifiez les résultats.

## 7. Défi
Proposez une configuration pour commandes traçables : clé, acks, idempotence, compression, timeouts, retries et traitement des erreurs.

## Dépannage
| Symptôme | Vérification |
|---|---|
| Connection refused | 9092 depuis hôte, 29092 depuis Compose |
| Unknown topic | Topic créé, nom exact |
| Callbacks absents | `poll` ou `flush` appelé |
| flush non nul | Messages en attente ou broker inaccessible |
| acks=all refusé | ISR et min ISR sur le cluster |

## Preuves
Sortie describe topic, callbacks, tableau de mesures, justification de clé/garanties, erreur provoquée et diagnostiquée. Aucun abandon silencieux.
