# Décision d'architecture — parcours Java-first

**Décision :** Java natif pour les APIs fondamentales ; Spring Kafka comme extension applicative ; Kafka Streams en Java.

## Contexte

Le dépôt de référence `formation--kafka-dotnet` fournit un découpage par jours/labs, un portail MkDocs, des exemples Java Spring Kafka, des modules de tests MockProducer/MockConsumer et des exemples Kafka Streams Java. Il reste multi-langages. Ses POM de test incluent notamment Spring Boot 3.2.2 et kafka-clients 3.6.1 : ces versions ne sont pas copiées comme baseline Kafka 4.0.

## Choix

### A. Java 21

Un seul JDK est utilisé durant le cursus. Kafka 4.0 requiert Java 17 minimum pour broker, Connect et outils ; les clients/Streams acceptent Java 11+. JDK 21 est un choix d'homogénéisation, pas un minimum Kafka.

### B. Producer / Consumer : client natif

M03 utilise `org.apache.kafka:kafka-clients:4.0.0` et `KafkaProducer`. M04 utilise `KafkaConsumer`, commits explicites et `ConsumerRebalanceListener`. Cela expose directement les APIs Apache et les garanties.

### C. Spring Kafka : séquence complémentaire

Un lab séparé montre `KafkaTemplate`, `@KafkaListener`, injection, error handlers, retry et DLT. La version est déterminée par la matrice officielle Spring Kafka / kafka-clients, pas par reprise d'un vieux POM.

### F. Kafka Streams

M06 utilise `kafka-streams:4.0.0`, `TopologyTestDriver`, fenêtres event-time et state stores.

### G. Kafka Connect

M07 commence par inventorier `/connector-plugins`. Un JDBC Sink n'est proposé que si son plugin exact est installé et testé. Un connecteur custom peut être développé en Java.

## Structure cible

```text
java/
  producer-basic/       # M03 API Producer native
  consumer-basic/       # M04 API Consumer native
  schema-avro/          # M05 Apache Avro + Apicurio 3
  producer-spring/      # extension Spring
  consumer-spring/      # extension Spring
  serialization-avro/   # M05 Avro + Registry
  streams-retail/       # M06 Kafka Streams
  connect-custom/       # connecteur Java optionnel
  testing/              # tests unitaires et intégration
```

## Conséquences

Python n'est plus un prérequis ni le fil conducteur. Les labs, corrigés, évaluations et scripts sont convertis progressivement. Les modules déclarent leurs propres versions et niveaux de validation.
