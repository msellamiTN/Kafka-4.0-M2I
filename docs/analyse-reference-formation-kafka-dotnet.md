# Analyse de la référence — formation--kafka-dotnet

Source examinée : [msellamiTN/formation--kafka-dotnet](https://github.com/msellamiTN/formation--kafka-dotnet), branche `main`.

## Éléments réutilisables

1. Progression par journées et modules : foundations → development → integration.
2. README de chaque module : durée, objectifs, architecture Mermaid, contexte métier, prérequis, commandes, tests et troubleshooting.
3. Labs courts et chaînés dans un scénario end-to-end.
4. Piste Java : exemples Spring Boot/Spring Kafka pour Producer et tests Kafka.
5. Pyramide de tests : mocks pour unité, EmbeddedKafka ou Testcontainers pour intégration, scénario réel pour E2E.
6. MkDocs Material et GitHub Actions pour documentation et publication.
7. Scripts de déploiement/test/nettoyage.

## Fichiers Java examinés

- [Producer Java lab 1.2a](https://github.com/msellamiTN/formation--kafka-dotnet/blob/main/day-01-foundations/module-02-producer/lab-1.2a-producer-basic/java/README.md)
- [Java testing README](https://github.com/msellamiTN/formation--kafka-dotnet/blob/main/day-03-integration/module-07-testing/java/README.md)
- [Java tests POM](https://github.com/msellamiTN/formation--kafka-dotnet/blob/main/day-03-integration/module-07-testing/java/pom.xml)
- [Tutorial Java Streams](https://github.com/msellamiTN/formation--kafka-dotnet/blob/main/day-03-integration/module-05-kafka-streams-ksqldb/TUTORIAL-JAVA.md)

Les snapshots étudiés sont archivés sous `references/formation-kafka-dotnet/` avec leur provenance.

## Écarts interdisant une copie directe

- La référence est multi-langages et conserve une piste .NET importante ; elle est hors périmètre apprenant Java-first.
- Certains POM sont alignés sur des versions historiques, par exemple Spring Boot 3.2.2 / kafka-clients 3.6.1.
- Certains README mélangent méthodes Spring Kafka de générations différentes et extraits illustratifs. Le code exécutable doit être validé séparément.
- Les nombres de débit, couvertures et résultats de tests ne sont pas transférables sans exécuter notre propre code.
- Testcontainers/EmbeddedKafka dépend des versions de bibliothèques et d'images retenues.

## Décision appliquée

Réutiliser l'organisation, la profondeur pédagogique, les schémas, les labs pas à pas, le troubleshooting, la pyramide de tests et les workflows de documentation. Implémenter une piste Java-first basée d'abord sur le client natif Kafka 4.0, Spring Kafka comme approfondissement et Kafka Streams Java.
