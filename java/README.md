# Carte d'implémentation Java — DATA2AI BIG-KAFKA 4.0

| Module | Implémentation Java | Validation |
|---|---|---|
| M03 | [Producer natif](producer-basic/) avec kafka-clients 4.0.0 | JUnit + MockProducer et test broker |
| M04 | [Consumer natif](consumer-basic/) avec kafka-clients 4.0.0 | JUnit + MockConsumer et rejeu broker |
| M05 | [Avro + Apicurio Registry](schema-avro/) | writer/reader unit test + intégration Registry |
| M06 | [Kafka Streams](../streams-java/) 4.0.0 | TopologyTestDriver + broker |
| M07 | Runtime Kafka Connect, connecteur Java optionnel | inventaire plugins REST |
| M08 | JUnit/Testcontainers/observabilité | rapports de tests et fault tests |

M05 emploie la version de Kafka Client gérée par les SerDes Apicurio Registry 3.0.6 (3.9.0), à titre d'exception documentée. Le broker de laboratoire reste Kafka 4.0.0 ; le client 3.9 est utilisé pour compatibilité du stack SerDes et ne doit pas être confondu avec le client 4.0 des modules M03/M04.

Spring Kafka sera une piste d'approfondissement séparée après compréhension des APIs natives.
