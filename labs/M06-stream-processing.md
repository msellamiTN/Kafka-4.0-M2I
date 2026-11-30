# M06 — Traitement de flux et Kafka Streams

**Durée :** 4 h — **Mission :** agréger les ventes par client sur des fenêtres de cinq minutes.

➡️ [Ouvrir le guide visuel complet M06](M06-guide-visuel.md)

## Démarrage Java
```bash
cd streams-java
mvn package
KAFKA_BOOTSTRAP_SERVERS=localhost:9092 mvn exec:java -Dexec.mainClass=com.data2ai.academy.OrdersAggregation
```

Kafka Streams est une bibliothèque Java. Le pipeline Python éventuel doit être nommé consume-transform-produce.

**Corrigé formateur :** `instructor/M06-corrige-formateur.md`.
