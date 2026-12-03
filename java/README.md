# Carte d'implémentation Java — DATA2AI BIG-KAFKA 4.0

| Module | Implémentation Java cible | Validation principale |
|---|---|---|
| M03 | kafka-clients Producer API | JUnit + MockProducer et intégration broker |
| M04 | kafka-clients Consumer API | JUnit + MockConsumer et rejeu contrôlé |
| M05 | Avro serializer/deserializer + Registry retenu | writer/reader unit test + intégration Registry |
| M06 | kafka-streams 4.0.0 | TopologyTestDriver + broker |
| M07 | Runtime Kafka Connect, connecteur Java optionnel | inventaire plugins REST et état task |
| M08 | JUnit, Testcontainers, observabilité | rapports CI + tests de panne contrôlés |

Cette carte fixe la cible. La présence d'une ligne ne signifie pas que le module est terminé ou testé.
