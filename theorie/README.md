# Parcours théorique — Apache Kafka 4.0

Chaque laboratoire est précédé d'une leçon **Learn** : objectifs, modèle mental, explication, illustration, exemple métier, synthèse et auto-évaluation. La progression suit Learn → Observe → Practice → Validate.

| Leçon | Théorie | Laboratoire |
|---|---|---|
| T01 | Event streaming, événements, architecture événementielle | M01 |
| T02 | Architecture Kafka, brokers, contrôleurs, clients et APIs | M01–M02 |
| T03 | Topics, partitions, journal, offsets, réplication et KRaft | M01–M02 |
| T04 | Producteurs, consommateurs, groupes et garanties de livraison | M03–M04 |
| T05 | Sérialisation, contrats de données, Avro et Schema Registry | M05 |
| T06 | Kafka Connect et Kafka Streams | M06–M07 |
| T07 | Sécurité, exploitation, observabilité et dimensionnement | M08–M09 |

## Référentiel et provenance

Contenu rédigé pour DATA2AI Academy. Les concepts Kafka sont recoupés avec la documentation officielle Apache Kafka 4.0 et Confluent. La structuration par objectifs, chapitres, activités, labs et évaluation s'inspire des pratiques de formation Linux Foundation. Ce cours n'est ni un cours officiel Confluent, ni un cours certifié Linux Foundation.

- [Apache Kafka 4.0 — Documentation](https://kafka.apache.org/40/documentation/)
- [Apache Kafka 4.0 — Design](https://kafka.apache.org/40/documentation/#design)
- [Confluent — Kafka Design](https://docs.confluent.io/kafka/design/index.html)
- [Confluent — Kafka fundamentals](https://docs.confluent.io/platform/current/get-started/kafka-basics.html)
- [Confluent — Schema Registry](https://docs.confluent.io/platform/current/schema-registry/fundamentals/index.html)
- [Confluent — Kafka Connect](https://docs.confluent.io/platform/current/connect/index.html)
- [Confluent — Kafka Streams](https://docs.confluent.io/platform/current/streams/concepts.html)
- [Linux Foundation — Catalogue de formation](https://training.linuxfoundation.org/full-catalog/)

## Illustrations

Les fichiers SVG dans assets/ sont des schémas originaux DATA2AI, pas des reproductions de figures d'éditeurs. Les liens officiels permettent d'approfondir les sujets et de consulter les diagrammes publiés par les projets. Les logos officiels ne sont pas incorporés sans autorisation.

## Critère de maîtrise

L'apprenant explique le concept, lit le schéma, prédit le comportement d'un scénario, puis vérifie sa prédiction dans le laboratoire.


## Galerie de références visuelles officielles

### Apache Kafka 4.0 — partitionnement d'un topic

![Figure Apache Kafka : producteurs écrivant dans les partitions P1 à P4 ; les événements ayant la même clé sont routés vers la même partition](https://kafka.apache.org/images/streams-and-tables-p1_p4.png)

**Crédit :** Apache Kafka Project, documentation *Introduction*, figure « This example topic has four partitions P1–P4 ». Source originale : [kafka.apache.org/40/getting-started/introduction](https://kafka.apache.org/40/getting-started/introduction/). Image servie depuis le site officiel : [streams-and-tables-p1_p4.png](https://kafka.apache.org/images/streams-and-tables-p1_p4.png). Consultation : 30 novembre 2026.

Cette illustration est intégrée depuis l'hébergement officiel Apache Kafka, sans copie locale ni modification. Pour toute redistribution autonome de l'image, vérifier les conditions de licence et conserver les mentions de provenance. Les schémas SVG DATA2AI du dépôt sont des créations originales et sont signalés comme tels.

## Parcours professionnel — figures et compétences

| Chapitre | Figure associée | Résultat attendu |
|---|---|---|
| T01 | [Event streaming](../assets/event-streaming.svg) | Concevoir un événement métier |
| T02 | [Quorum KRaft](../assets/diagrams/kraft-quorum.svg) | Expliquer plan de contrôle et données |
| T03 | [Réplication / ISR](../assets/diagrams/replication-isr.svg) | Raisonner sur durabilité et disponibilité |
| T04 | [Producer](../assets/diagrams/producer-acks.svg), [Consumer groups](../assets/diagrams/consumer-groups.svg), [Delivery](../assets/diagrams/delivery-semantics.svg) | Choisir garanties et commits |
| T05 | [Schema evolution](../assets/diagrams/schema-evolution.svg) | Faire évoluer un contrat |
| T06 | [Connect](../assets/diagrams/connect-architecture.svg), [Streams](../assets/diagrams/streams-topology.svg) | Concevoir un pipeline intégré |
| T07 | [Architecture Kafka](../assets/kafka-architecture.svg) | Sécuriser et diagnostiquer |

## Parcours autonome

- [Guide de l'apprenant](guide-autonomie.md)
- [Glossaire](glossaire.md)
- [Quiz final et corrigé formateur](../evaluations/quiz-final.md)
- [Références et crédits des visuels](../references/credits-visuels.md)

Les SVG de ce dépôt sont originaux DATA2AI. Les figures Apache/Confluent sont référencées et créditées dans leur contexte. Ce cours n'est ni officiel, ni approuvé, ni certifié par ces organisations.
