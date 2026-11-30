# DATA2AI Academy — BIG-KAFKA 4.0
## Ingénierie du streaming événementiel avec Apache Kafka

[![Cours](https://img.shields.io/badge/Formation-auto--rythmée-blue)]()
[![Kafka](https://img.shields.io/badge/Apache%20Kafka-4.0-black)]()
[![Environnement](https://img.shields.io/badge/Ubuntu-Docker%20Compose-orange)]()
[![Langue](https://img.shields.io/badge/Langue-Fran%C3%A7ais-blue)]()

Parcours autonome et progressif en français, construit à partir du programme M2i BIG-KAFKA 4.0 et enrichi de cours théoriques illustrés, de laboratoires guidés et d'un projet intégrateur.

> **Approche pédagogique :** Learn → Observe → Practice → Validate. Chaque laboratoire est précédé d'une leçon théorique illustrée.

## Positionnement

| Élément | Description |
|---|---|
| Public | Développeurs, ingénieurs data, architectes applicatifs |
| Prérequis | Bases Python/Java et ligne de commande Linux |
| Niveau | Intermédiaire |
| Durée indicative | 30 à 35 heures |
| Modalité | Autoformation, cours, labs, défis et capstone |
| Environnement | Ubuntu, Docker Engine, Docker Compose, Python, JupyterLab |
| Langages | Python pour Producer/Consumer ; Java pour Kafka Streams |

## Parcours Learn — cours théoriques

| Leçon | Sujet | Laboratoire |
|---|---|---|
| T01 | Event streaming, événements et architectures événementielles | M01 |
| T02 | Architecture Kafka, brokers, contrôleurs, clients et APIs | M01–M02 |
| T03 | Topics, partitions, journal, offsets, réplication et KRaft | M01–M02 |
| T04 | Producteurs, consommateurs, groupes et garanties de livraison | M03–M04 |
| T05 | Sérialisation, contrats, Avro et Schema Registry | M05 |
| T06 | Kafka Connect et Kafka Streams | M06–M07 |
| T07 | Sécurité, exploitation, observabilité et dimensionnement | M08–M09 |

➡️ **[Accéder aux cours théoriques](theorie/README.md)**

## Parcours Practice — laboratoires

| Module | Compétence | Durée |
|---|---|---:|
| M00 | Préparer Ubuntu/Docker/Jupyter | 1 h 30 |
| M01 | Fondamentaux, architecture, KRaft | 3 h |
| M02 | Administration et exploitation | 3 h |
| M03 | Producteurs Python | 3 h 30 |
| M04 | Consommateurs et consumer groups | 3 h 30 |
| M05 | Avro et Schema Registry | 3 h |
| M06 | Traitement de flux et Kafka Streams | 4 h |
| M07 | Kafka Connect | 3 h |
| M08 | Fiabilité, performances et dépannage | 3 h |
| M09 | Projet intégrateur Retail Real-Time Intelligence | 5 h |

➡️ **[Index des laboratoires](labs/README.md)**

## Illustrations pédagogiques

Les SVG sont des schémas originaux DATA2AI conçus pour le cours. Une figure officielle Apache Kafka est intégrée depuis le site source avec crédit et lien dans le cours T03 :
- [Architecture événementielle](assets/event-streaming.svg)
- [Architecture logique Kafka](assets/kafka-architecture.svg)
- [Topics et partitions](assets/topic-partitions.svg)

Les références vers les documentations officielles Apache Kafka, Confluent et Linux Foundation, ainsi que les crédits des visuels tiers, sont regroupées dans [le parcours théorique](theorie/README.md). Les SVG ne sont pas des reproductions de figures propriétaires ; les pages officielles sont proposées pour consulter leurs propres schémas et approfondir les sujets.

## Cas fil rouge : Retail Real-Time Intelligence

Une marketplace traite les commandes, paiements, mouvements de stock et activités clients en temps réel. Topics : retail.orders, retail.payments, retail.inventory, retail.customer-events, retail.orders-enriched et retail.orders.dlq.

## Démarrage rapide

```bash
cp .env.example .env
# Remplacer le jeton Jupyter
docker compose up -d --build
docker compose ps
```

- JupyterLab : http://localhost:8888
- Kafka UI : http://localhost:8080
- Kafka depuis Ubuntu : localhost:9092
- Kafka depuis les conteneurs : kafka:29092

Services d'intégration optionnels : `docker compose --profile integration up -d --build`.

Voir [docs/installation.md](docs/installation.md) avant le premier démarrage.

## Précision technique

- Kafka 4.0 utilise KRaft ; ZooKeeper n'est pas utilisé.
- Le Compose de base est mono-broker : il ne démontre ni réplication ni haute disponibilité.
- Les notions de réplication nécessitent une topologie multi-brokers distincte.
- Kafka Streams est une bibliothèque Java. Le processeur Python consume-transform-produce est une extension pédagogique, pas Kafka Streams.
- Schema Registry et Kafka Connect sont des services distincts du broker ; vérifier les versions, sérialiseurs et plugins ensemble.
- L'environnement est destiné à l'apprentissage, pas à la production.

## Évaluation

| Composante | Pondération |
|---|---:|
| Quiz théoriques | 20 % |
| Travaux pratiques | 40 % |
| Projet intégrateur | 40 % |

**Éditeur pédagogique : DATA2AI Academy** — Comprendre → Observer → Construire → Valider → Diagnostiquer.

## Parcours autonome professionnalisé

- [Guide de l'apprenant](theorie/guide-autonomie.md)
- [Cours théoriques T01–T07](theorie/README.md)
- [Glossaire Kafka](theorie/glossaire.md)
- [Quiz final](evaluations/quiz-final.md)
- [Références et crédits visuels](references/credits-visuels.md)

Les figures originales sont dans `assets/diagrams/`. Les visuels tiers sont attribués et référencés dans leur source. Ce cours est indépendant de l'Apache Software Foundation, Confluent et Linux Foundation.
