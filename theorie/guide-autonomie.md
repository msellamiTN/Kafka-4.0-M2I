# Guide de l'apprenant — Kafka 4.0 Java-first

## Finalité

Construire les compétences d'ingénierie du streaming événementiel avec Java 21, Maven et Apache Kafka 4.0. La progression va des APIs natives aux abstractions applicatives, puis au traitement de flux et à l'intégration.

## Prérequis

- Java : classes, objets, exceptions, collections, generics et bases des streams Java.
- Maven : dépendances, lifecycle et tests.
- Ligne de commande Linux et Git.
- Bases réseau TCP/IP, JSON et architecture distribuée.
- Docker pour démarrer les environnements de TP.

## Résultats d'apprentissage

Concevoir topics et clés, produire et consommer avec Java, maîtriser groupes/offsets, gérer contrats Avro, construire une topologie Streams, opérer Connect, tester du code et diagnostiquer un pipeline.

## Parcours indicatif — environ 33 h

| Phase | Travail | Durée |
|---|---|---:|
| M00 | JDK, Maven, Docker et accès Kafka | 1 h 30 |
| M01–M02 | Architecture, KRaft, topics, partitions, réplication | 6 h |
| M03–M04 | Producer et Consumer Java natifs | 7 h |
| M05 | Avro et Schema Registry | 3 h |
| M06 | Kafka Streams Java | 4 h |
| M07 | Kafka Connect | 3 h |
| M08 | Tests, fiabilité et observabilité | 3 h 30 |
| M09 | Capstone et soutenance | 5 h |

Durées provisoires, à mesurer lors d'une cohorte pilote.

## Progression

1. Learn : lire les objectifs et le modèle.
2. Observe : tracer le flux sur un diagramme.
3. Predict : noter le résultat attendu avant la commande.
4. Practice : implémenter une étape.
5. Validate : exécuter assertions et tests.
6. Reflect : expliquer résultat, limites et compromis.

## Java natif puis Spring

Le Producer/Consumer natif montre KafkaProducer, ProducerRecord, KafkaConsumer, ConsumerRecords et AdminClient. Une séquence ultérieure compare ces APIs avec Spring Kafka (KafkaTemplate, @KafkaListener) sans masquer la configuration du client sous-jacent.

## Evaluation

Quiz 20 %, labs 40 %, capstone 40 %. Une démonstration n'est validée que si elle est reproductible et accompagnée de preuves.

## Limites

Le Compose de base est mono-broker : il ne prouve ni réplication, ni HA. L'idempotence n'est pas déduplication métier. Une transaction Kafka n'englobe pas automatiquement une base SQL. Registry et Connect sont testés sur les versions exactes retenues.
