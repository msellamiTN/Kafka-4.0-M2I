# M06 — Traitement de flux et Kafka Streams

![Topologie](../assets/diagrams/streams-topology.svg)

## Deux parcours distincts
- Kafka Streams : bibliothèque Java officielle.
- Python consume-transform-produce : application Python de traitement, pas Kafka Streams.

## Objectifs
Distinguer stateless/stateful, KStream/KTable, event time/processing time, fenêtres, state stores, changelog et garanties.

## 1. Préparer
Java 21 et Maven requis :
```bash
java -version
mvn -version
docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --create --if-not-exists --topic retail.customer-sales-5m --partitions 3 --replication-factor 1
cd streams-java
mvn package
KAFKA_BOOTSTRAP_SERVERS=localhost:9092 mvn exec:java -Dexec.mainClass=com.data2ai.academy.OrdersAggregation
```
Le projet dépend de `org.apache.kafka:kafka-streams:4.0.0`. L'application utilise `event_time` ISO-8601 comme event time et agrège les montants en centimes. Le parseur de démonstration est volontairement minimal ; un système réel doit utiliser un parseur JSON complet et valider le contrat.

## 2. Mission
La topologie lit `retail.orders`, extrait `customer_id` et `amount`, agrège par client sur fenêtre tumbling de cinq minutes avec une période de grâce d'une minute, puis publie `retail.customer-sales-5m`. Comparez le résultat à un calcul indépendant. Les enregistrements de sortie sont des mises à jour d'agrégat, pas nécessairement un seul résultat final par fenêtre.

## 3. Modèle temporel
- Processing time : horloge du processus.
- Event time : timestamp porté par l'événement et extrait par l'application.
- Ingestion time : moment où Kafka reçoit l'enregistrement.
Un événement tardif peut arriver après la fenêtre logique ; son traitement dépend du grace period et de la politique de late records.

## 4. Défi
Injectez un événement ancien avant/après grace period. Expliquez le résultat, la clé d'agrégation et le traitement d'un event_id dupliqué.

## 5. Exactly-once
Kafka Streams propose des modes exactly-once configurables ; la portée dépend de la configuration et couvre les opérations Kafka concernées. Une écriture HTTP/SQL externe n'est pas automatiquement atomique avec offsets et state stores.

## Dépannage
- ClassNotFound : Java/Maven/dépendances.
- Désérialisation : type/format réel.
- Pas de sortie : source vide, clé, fenêtre ou timestamp.
- Facteur de réplication : topics internes compatibles avec broker unique.
- État perdu : application.id, state.dir, changelog et volumes.

## Preuves
Topologie, code Java, build, événements d'entrée/sortie, politique event-time/grace et limites de garantie.
