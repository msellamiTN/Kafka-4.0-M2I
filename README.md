# DATA2AI Academy — BIG-KAFKA 4.0
## Ingénierie du streaming événementiel avec Apache Kafka

[![Cours](https://img.shields.io/badge/Formation-auto--rythmée-blue)]()
[![Kafka](https://img.shields.io/badge/Apache%20Kafka-4.0-black)]()
[![Environnement](https://img.shields.io/badge/Ubuntu-Docker%20Compose-orange)]()
[![Langue](https://img.shields.io/badge/Langue-Fran%C3%A7ais-blue)]()

Parcours autonome en français, construit à partir du programme M2i BIG-KAFKA 4.0 et enrichi de théorie illustrée, laboratoires, défis de raisonnement et projet intégrateur.

> **Méthode :** Anticiper → Expérimenter → Diagnostiquer → Décider → Prouver. L'apprenant ne se contente pas de suivre une recette : il formule des hypothèses, lit les preuves et défend ses choix.

## Positionnement

| Élément | Description |
|---|---|
| Public | Développeurs, ingénieurs data, architectes applicatifs |
| Prérequis | Bases Python/Java et ligne de commande Linux |
| Niveau | Intermédiaire |
| Durée indicative | 30 à 35 heures, hors approfondissements |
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

➡️ [Cours théoriques](theorie/README.md)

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

➡️ [Index des laboratoires](labs/README.md)

### Design pédagogique pratique

Chaque TP s'appuie sur des prédictions, des expériences contrôlées, des incidents à diagnostiquer, des décisions techniques et des preuves reproductibles.

- [Standard pédagogique et progression](docs/methode-pedagogique.md)
- [Atelier transversal de raisonnement Kafka](labs/atelier-raisonnement-kafka.md)
- [Grille d'évaluation pratique](evaluations/grille-evaluation-pratique.md)

## Cas fil rouge : Retail Real-Time Intelligence

Une marketplace traite commandes, paiements, mouvements de stock et activités clients en temps réel. Topics : `retail.orders`, `retail.payments`, `retail.inventory`, `retail.customer-events`, `retail.orders-enriched` et `retail.orders.dlq`.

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

La correction valorise la qualité du raisonnement et des preuves, pas seulement le résultat final.

## Ressources

- [Guide de l'apprenant](theorie/guide-autonomie.md)
- [Cours théoriques T01–T07](theorie/README.md)
- [Glossaire Kafka](theorie/glossaire.md)
- [Quiz final](evaluations/quiz-final.md)
- [Références et crédits visuels](references/credits-visuels.md)

Les figures originales sont dans `assets/diagrams/`. Ce cours est indépendant de l'Apache Software Foundation, Confluent et Linux Foundation.
