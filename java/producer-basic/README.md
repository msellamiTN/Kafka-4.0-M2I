# M03 — Producer Java natif

## Prérequis

JDK 21, Maven 3.9.x, Docker Compose et Kafka 4.0.0. Créer le topic `retail.orders` avec trois partitions et RF=1 dans le Compose local.

## Compiler et tester

```bash
cd java/producer-basic
mvn test
mvn package
```

## Produire

```bash
KAFKA_BOOTSTRAP_SERVERS=localhost:9092 mvn exec:java \
  -Dexec.mainClass=com.data2ai.academy.producer.OrdersProducer \
  -Dexec.args="100"
```

Chaque événement utilise `order_id` comme clé et `amount_minor` en centimes. Le callback affiche topic, partition et offset. Le compteur de callback mesure la livraison confirmée au client Kafka, pas le traitement par un consumer.

Les tests JUnit couvrent les invariants de construction de l'événement. La publication sur broker doit être vérifiée séparément en environnement d'intégration.
