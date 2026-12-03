# M04 — Consumer Java natif

## Compiler et tester
```bash
cd java/consumer-basic
mvn test
mvn package
```

## Consommer
```bash
KAFKA_BOOTSTRAP_SERVERS=localhost:9092 KAFKA_GROUP_ID=retail-orders-consumer-v1 \
  mvn exec:java -Dexec.mainClass=com.data2ai.academy.consumer.OrdersConsumer -Dexec.args="20"
```
Le POM ne configure pas encore le plugin exec-maven-plugin ; utiliser IDE / classpath Maven pour exécuter tant que le plugin n'est pas ajouté.

## Garanties
Auto-commit est désactivé. Le commit a lieu après un poll traité sans erreur. Si le traitement d'un record échoue, le processus s'arrête avant le commit de ce lot. Ce pattern évite l'avancement silencieux après erreur, mais un traitement par lot peut rejouer des records déjà traités dans le même lot. Une application réelle doit suivre l'avancement par partition et choisir retry borné, DLQ et idempotence métier.
