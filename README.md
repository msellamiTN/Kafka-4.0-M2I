# DATA2AI Academy — BIG-KAFKA 4.0
## Ingénierie du streaming événementiel avec Apache Kafka

[![Cours](https://img.shields.io/badge/Formation-auto--rythmée-blue)]()
[![Kafka](https://img.shields.io/badge/Apache%20Kafka-4.0-black)]()
[![Environnement](https://img.shields.io/badge/Ubuntu-Docker%20Compose-orange)]()
[![Langue](https://img.shields.io/badge/Langue-Fran%C3%A7ais-blue)]()

Ce dépôt contient le parcours pratique **BIG-KAFKA 4.0** de DATA2AI Academy. Il transforme le programme M2i « BIG-KAFKA — Ingestion de données avec Kafka 4.0 » (2 jours, 14 heures) en un parcours autonome, progressif et centré sur la pratique.

> **Référentiel pédagogique :** le plan M2i fourni par l'apprenant. Ses thèmes sont conservés : fondamentaux, architecture/KRaft, installation, producteurs, consommateurs, Avro/Schema Registry, Kafka Streams et Kafka Connect. Les compléments opérationnels sont identifiés comme extensions pédagogiques.

## Positionnement

| Élément | Description |
|---|---|
| Public | Développeurs, ingénieurs data, architectes applicatifs |
| Prérequis | Bases de programmation Python, Java ou C# ; ligne de commande Linux |
| Niveau | Intermédiaire |
| Durée indicative | 30 à 35 heures |
| Modalité | Autoformation, labs guidés, défis et capstone |
| Environnement | Ubuntu, Docker Engine, Docker Compose, Python, JupyterLab |
| Langages | Python pour Producer/Consumer ; Java pour Kafka Streams |
| Approche | 20–25 % concepts, 75–80 % pratique |

## Objectifs pédagogiques

À l'issue du parcours, l'apprenant sait :
1. Expliquer l'architecture distribuée de Kafka et le journal d'événements.
2. Déployer un environnement Kafka 4.0 en mode KRaft.
3. Administrer topics, partitions, offsets et politiques de rétention.
4. Développer des producteurs et consommateurs Python.
5. Maîtriser clés, partitionnement, acknowledgements, batching et commits.
6. Mettre en œuvre des contrats d'événements avec Avro et un registre de schémas.
7. Construire une application Apache Kafka Streams en Java.
8. Configurer et exploiter Kafka Connect.
9. Diagnostiquer les problèmes de livraison, de consommation et d'intégration.
10. Réaliser un pipeline événementiel de bout en bout.

## Parcours

| Module | Compétence | Durée |
|---|---|---:|
| M00 | Préparer l'environnement Ubuntu/Docker/Jupyter | 1 h 30 |
| M01 | Fondamentaux, architecture, KRaft | 3 h |
| M02 | Installation, administration et exploitation | 3 h |
| M03 | Développement des producteurs Python | 3 h 30 |
| M04 | Développement des consommateurs et consumer groups | 3 h 30 |
| M05 | Sérialisation, Avro et Schema Registry | 3 h |
| M06 | Traitement de flux et Kafka Streams | 4 h |
| M07 | Intégration avec Kafka Connect | 3 h |
| M08 | Fiabilité, performances et dépannage | 3 h |
| M09 | Projet intégrateur Retail Real-Time Intelligence | 5 h |

## Cas fil rouge : Retail Real-Time Intelligence

Une marketplace doit traiter les commandes, paiements, mouvements de stock et activités clients en temps réel.

Topics proposés :
- `retail.orders`
- `retail.payments`
- `retail.inventory`
- `retail.customer-events`
- `retail.orders-enriched`
- `retail.orders.dlq`

Le cas métier est réutilisé dans les exercices producteurs, consommateurs, contrats de données, traitements de flux et intégration.

## Démarrage rapide

```bash
cp .env.example .env
# Modifier le jeton Jupyter dans .env
docker compose up -d --build
docker compose ps
```

- JupyterLab : http://localhost:8888
- Kafka UI : http://localhost:8080
- Kafka depuis Ubuntu : `localhost:9092`
- Kafka depuis les conteneurs : `kafka:29092`

Pour les services d'intégration optionnels :

```bash
docker compose --profile integration up -d --build
```

Voir [docs/installation.md](docs/installation.md) avant le premier démarrage.

## Règles importantes de précision technique

- Kafka 4.0 fonctionne en mode **KRaft** ; ZooKeeper n'est pas utilisé.
- Le Compose de base est volontairement mono-broker : il sert à apprendre et développer localement. Il ne démontre pas la haute disponibilité ni le basculement des réplicas.
- La réplication est étudiée avec une topologie multi-brokers distincte dans M02/M08.
- **Kafka Streams est une bibliothèque Java**. Le parcours Python propose un consommateur-transformateur-producteur Python, qui ne doit pas être présenté comme Kafka Streams.
- Schema Registry et Kafka Connect sont des services distincts du broker. Les images, plugins et sérialiseurs doivent être testés et versionnés ensemble.
- Ce laboratoire est destiné à l'apprentissage, pas à la production.

## Méthode de chaque laboratoire

Chaque lab doit contenir : mission métier, objectifs mesurables, architecture, pré-vol, concepts utiles, étapes guidées, défi autonome, validation automatique, dépannage, quiz, solution de référence et preuves attendues.

## Évaluation

| Composante | Pondération |
|---|---:|
| Quiz et vérification des concepts | 20 % |
| Travaux pratiques des modules | 40 % |
| Projet intégrateur | 40 % |

Seuil conseillé : 70 %, avec validation obligatoire des points critiques de fiabilité et de compréhension des garanties de livraison.

## Arborescence

```text
.
├── README.md
├── VERSIONS.md
├── requirements.txt
├── Dockerfile.jupyter
├── docker-compose.yml
├── .env.example
├── docs/
├── labs/
├── notebooks/
├── src/
├── schemas/
├── streams-java/
├── connect/
└── scripts/
```

## Références officielles

- [Documentation Apache Kafka](https://kafka.apache.org/documentation/)
- [Kafka 4.0 — Upgrade Guide](https://kafka.apache.org/40/getting-started/upgrade/)
- [Kafka Streams](https://kafka.apache.org/documentation/streams/)
- [Client Python confluent-kafka](https://docs.confluent.io/kafka-clients/python/current/overview.html)

**Éditeur pédagogique : DATA2AI Academy** — *Comprendre → Observer → Construire → Valider → Diagnostiquer.*
