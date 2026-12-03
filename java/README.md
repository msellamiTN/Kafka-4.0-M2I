# Carte d'implémentation Java — DATA2AI BIG-KAFKA 4.0

| Module | Implémentation Java | Validation |
|---|---|---|
| M03 | [Producer natif](producer-basic/) avec kafka-clients 4.0.0 | JUnit + essai broker |
| M04 | [Consumer natif](consumer-basic/) avec kafka-clients 4.0.0 | JUnit + rejeu broker |
| M05 | Avro serializer/deserializer + Registry sélectionné | writer/reader + intégration Registry |
| M06 | [Kafka Streams](../streams-java/) 4.0.0 | TopologyTestDriver + broker |
| M07 | Runtime Kafka Connect et connecteur Java optionnel | inventaire plugins REST |
| M08 | JUnit/Testcontainers/observabilité | rapports de tests et fault tests |

Spring Kafka sera une piste d'approfondissement séparée après compréhension des APIs natives.
