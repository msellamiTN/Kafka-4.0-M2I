# DATA2AI Academy — BIG-KAFKA 4.0
## Ingénierie du streaming événementiel avec Apache Kafka — parcours Java

[![Kafka](https://img.shields.io/badge/Apache%20Kafka-4.0-black)]() [![Java](https://img.shields.io/badge/Java-21-orange)]() [![Maven](https://img.shields.io/badge/Build-Maven-blue)]()

Parcours autonome professionnel en français : théorie illustrée, laboratoires Java progressifs, tests, défis de diagnostic, corrigés formateur séparés et capstone Retail Real-Time Intelligence.

> **Méthode :** Learn → Observe → Predict → Practice → Validate → Reflect.

## Référentiel qualité

- [Standard de qualité pédagogique](docs/standard-qualite-pedagogique.md)
- [Audit du support de référence](docs/audit-support-apache-kafka-4.md)
- [Matrice Learn / Practice / Assessment](docs/matrice-alignement-support-parcours.md)
- [Décision d’architecture Java-first](docs/architecture-java-first.md)
- [Analyse du dépôt de référence](docs/analyse-reference-formation-kafka-dotnet.md)

Le dépôt [formation--kafka-dotnet](https://github.com/msellamiTN/formation--kafka-dotnet) sert de référence d'organisation pédagogique et d'exemples Java. Il n'est pas un référentiel de versions à recopier : les implémentations .NET ne font pas partie de la piste apprenant.

## Positionnement

| Élément | Cible |
|---|---|
| Public | Développeurs Java, ingénieurs Data, architectes et exploitants |
| Niveau | Débutant Kafka → intermédiaire/avancé |
| Prérequis | Java, Maven, Git, Linux CLI, réseau et JSON |
| Java de formation | JDK 21 (standard du cursus) |
| Broker | Apache Kafka 4.0.0, KRaft |
| Langage | Java 21 |
| Build | Maven / Maven Wrapper |
| API principale | Apache Kafka Java Client (4.0.0 ; M05 utilise 3.9.0) |
| Framework applicatif | Spring Boot / Spring Kafka dans des labs dédiés |
| Tests | JUnit 5, MockProducer/MockConsumer, TopologyTestDriver, intégration dédiée |

Kafka 4.0 exige Java 17 minimum pour broker, Connect et outils ; clients et Streams prennent en charge Java 11+. Le cours standardise JDK 21. M05 utilise Kafka Client 3.9.0 pour s'aligner sur les SerDes Apicurio Registry 3.0.6 ; les clients Kafka 3.x sont compatibles avec le broker 4.0 selon la matrice Apache. Voir [compatibilité Java Kafka 4.0](https://kafka.apache.org/40/operations/java-version/).

## Parcours Learn

| Leçon | Sujet | Pratique |
|---|---|---|
| T01 | Event streaming, événements et architecture | M01 |
| T02 | Brokers, KRaft, topics et stockage | M01–M02 |
| T03 | Partitionnement, réplication, ISR et rétention | M02 |
| T04 | Java Producer API : callbacks, acks, idempotence | M03 |
| T05 | Java Consumer API : groupes, commits, rebalances | M04 |
| T06 | Avro, Schema Registry et évolution | M05 |
| T07 | Kafka Streams Java : état, event time et fenêtres | M06 |
| T08 | Kafka Connect : workers, plugins, converters | M07 |
| T09 | Tests, fiabilité, performances et observabilité | M08 |
| T10 | Projet Retail Real-Time Intelligence | M09 |

[Parcours théorique](theorie/README.md) · [Index des laboratoires](labs/README.md)

## Parcours Practice

| Module | Compétence | Durée indicative |
|---|---|---:|
| M00 | Préparer l'environnement | 1 h 30 |
| M01 | Fondamentaux Kafka et KRaft | 3 h |
| M02 | Administration et opérations multi-brokers | 3 h |
| M03 | Producer Java | 3 h 30 |
| M04 | Consumer Java et groupes | 3 h 30 |
| M05 | Avro et Schema Registry | 3 h |
| M06 | Kafka Streams Java | 4 h |
| M07 | Kafka Connect | 3 h |
| M08 | Tests, observabilité et fiabilité | 4 h |
| M09 | Capstone Retail | 5 h |

Durées provisoires à mesurer en cohorte pilote.

## Architecture Java-first

- **Java natif (kafka-clients)** enseigne les APIs Producer et Consumer sans abstraction masquante.
- **Spring Kafka** intervient ensuite pour KafkaTemplate, @KafkaListener, error handlers, retry et DLT.
- **Avro + Apicurio Registry 3** est le chemin de sérialisation du M05.
- **Kafka Streams** est développé en Java avec la bibliothèque officielle.
- **Kafka Connect** est étudié comme runtime distinct, administré par REST ; un connecteur custom peut être développé en Java.
- Python n'est pas requis pour les objectifs obligatoires de la piste principale.

## Fil rouge Retail

Marketplace simulée : commandes, paiements, stocks et activité client. Topics, clés et invariants sont définis dans [le catalogue métier](docs/domain-event-catalog.md).

## Démarrage de l'infrastructure

```bash
cp .env.example .env
docker compose up -d
docker compose ps
bash scripts/validate-course.sh
```

Portainer `https://localhost:9443`, Kafka UI `http://localhost:8080`. Bootstrap depuis l'hôte : `localhost:9092`; depuis Compose : `kafka:29092`.

Le Compose de base est mono-broker et ne démontre pas la réplication/HA. Les expériences ISR/failover utilisent exclusivement M02 multi-nœuds.

## Règles de rigueur

- Ordre garanti par partition, pas globalement.
- Offsets propres à chaque partition.
- Idempotence producteur n'est pas déduplication métier.
- Commit consumer et écriture externe ne sont pas automatiquement atomiques.
- Exactly-once Kafka ne couvre pas automatiquement SQL/HTTP.
- Registry, serializer et wire format doivent être explicitement compatibles.
- Connect worker démarré ne garantit pas la présence d'un plugin.
- Le statut des tests est déclaré honnêtement : statique, unitaire, intégration ou VM.

## Évaluation

Quiz 20 %, labs 40 %, capstone 40 %. La qualité des preuves, le diagnostic et la justification des compromis sont évalués.

## Ressources

- [Guide apprenant](theorie/guide-autonomie.md)
- [Glossaire](theorie/glossaire.md)
- [Quiz final](evaluations/quiz-final.md)
- [Grille d'évaluation](evaluations/grille-evaluation-pratique.md)
- [Registre des versions](VERSIONS.md)

Cours indépendant de l'Apache Software Foundation, Confluent et Linux Foundation.
