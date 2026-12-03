# M04 — Consumer Java natif

## Compiler et tester
```bash
cd java/consumer-basic
mvn test
mvn package
```

Les tests valident le contrat et utilisent `MockConsumer` pour vérifier le commit de la position suivante, après traitement réussi, sans broker réel.

## Consommer
```bash
KAFKA_BOOTSTRAP_SERVERS=localhost:9092 \
KAFKA_GROUP_ID=retail-orders-consumer-v1 \
  mvn exec:java \
  -Dexec.mainClass=com.data2ai.academy.consumer.OrdersConsumer \
  -Dexec.args="20"
```

Auto-commit est désactivé. Le code valide puis traite chaque record et commite la position `record.offset()+1` pour sa partition. Si le traitement échoue, l'offset du record fautif n'est pas committé. Des effets réussis avant l'échec peuvent être rejoués selon la progression commitée : le traitement métier doit être idempotent.

**Limite :** `MockConsumer` ne teste pas un vrai rebalance de groupe ni un crash broker ; ces scénarios sont des tests d'intégration.
