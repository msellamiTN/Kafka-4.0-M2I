# M04 — Consumer Java natif

## Compiler et tester

```bash
cd java/consumer-basic
mvn test
mvn package
```

## Consommer

```bash
KAFKA_BOOTSTRAP_SERVERS=localhost:9092 \
KAFKA_GROUP_ID=retail-orders-consumer-v1 \
  mvn exec:java \
  -Dexec.mainClass=com.data2ai.academy.consumer.OrdersConsumer \
  -Dexec.args="20"
```

Auto-commit est désactivé. Le code commit après un poll traité sans erreur. Si un record échoue, le processus s'arrête avant le commit du lot : les records valides précédemment traités dans ce même poll peuvent être rejoués. C'est un comportement at-least-once ; l'effet métier doit être idempotent. Le module avancé traite les commits par partition, retries et DLQ.
