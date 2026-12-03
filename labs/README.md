# Guide des laboratoires — parcours Java-first

Suivre M00 à M09. La piste principale utilise Java 21, Maven et les APIs officielles Apache Kafka. Les APIs natives sont étudiées avant les abstractions applicatives.

| Module | Sujet | Guide |
|---|---|---|
| M00 | Environnement JDK/Docker/Kafka | [Guide VM](M00-guide-visuel.md) |
| M01 | Fondamentaux et KRaft | [Guide](M01-guide-visuel.md) · [Journal](M01-journal.md) |
| M02 | Administration / réplication | [Guide](M02-guide-visuel.md) · [Journal](M02-journal.md) |
| M03 | Producer Java | [Guide Java](M03-guide-visuel.md) |
| M04 | Consumer Java | [Guide Java](M04-guide-visuel.md) |
| M05 | Avro Java et Apicurio Registry | [Guide](M05-guide-visuel.md) · [Projet Maven](../java/schema-avro/) |
| M06 | Kafka Streams Java | [Guide](M06-guide-visuel.md) |
| M07 | Kafka Connect | [Guide](M07-guide-visuel.md) |
| M08 | Tests, observabilité et fiabilité | [Guide](M08-guide-visuel.md) |
| M09 | Capstone Retail | [Projet](M09-guide-visuel.md) |

## Architecture des langages

- M03/M04 : Java natif, `org.apache.kafka:kafka-clients:4.0.0`.
- M05 : Avro Java et Apicurio Registry 3.0.6 ; Kafka Client 3.9.0 explicitement pour les SerDes Apicurio, compatible avec le broker Kafka 4.0.
- Labs applicatifs : Spring Boot / Spring Kafka dans des projets distincts.
- M06 : Java natif, `org.apache.kafka:kafka-streams:4.0.0`.
- M07 : Kafka Connect, avec développement Java optionnel d'un connecteur.
- Python n'est pas requis pour accomplir les objectifs de la piste principale.

## Standard de laboratoire

Chaque lab comporte : contexte métier, objectifs mesurables, prérequis, schéma, code complet, étapes exécutables, résultats attendus, prédictions, assertions, cas négatifs, dépannage, remise à zéro, livrables et barème.

## Validation

Distinguer contenu préparé, validation statique, tests unitaires, intégration avec Kafka/Registry/Connect et reproduction sur VM cible. Un `mvn test` qui utilise des mocks n'est pas un test d'intégration Kafka.
