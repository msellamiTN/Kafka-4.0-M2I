# DATA2AI Academy — BIG-KAFKA 4.0
## Ingénierie du streaming événementiel avec Apache Kafka

[![Formation](https://img.shields.io/badge/Formation-auto--rythmée-blue)]()
[![Kafka](https://img.shields.io/badge/Apache%20Kafka-4.0-black)]()
[![Langue](https://img.shields.io/badge/Langue-Fran%C3%A7ais-blue)]()

Parcours autonome en français, avec théorie illustrée, laboratoires progressifs, défis de raisonnement, corrigés formateur séparés et projet intégrateur Retail Real-Time Intelligence.

> **Méthode :** Anticiper → Expérimenter → Diagnostiquer → Décider → Prouver.

## Référentiel qualité et conception pédagogique

- [Standard de qualité pédagogique](docs/standard-qualite-pedagogique.md)
- [Audit du support source Apache Kafka 4.0](docs/audit-support-apache-kafka-4.md)
- [Matrice d’alignement Learn / Practice / Assessment](docs/matrice-alignement-support-parcours.md)

Le support présentiel fourni sert de référence de couverture ; le parcours GitHub conserve ses propres choix d’environnement et explicite les différences de langage et d’intégration.

## Positionnement
| Élément | Description |
|---|---|
| Public | Développeurs, ingénieurs data, architectes applicatifs |
| Prérequis | Bases Python/Java et ligne de commande Linux |
| Niveau | Intermédiaire |
| Durée indicative | 30 à 35 h |
| Environnement | Ubuntu, Docker Engine/Compose, Portainer CE, Python, JupyterLab, Java 21+ et Maven pour Streams |
| Langages | Python (Producer/Consumer), Java (Kafka Streams) |

## Parcours Learn
| Leçon | Sujet | Laboratoire |
|---|---|---|
| T01 | Event streaming et architectures événementielles | M01 |
| T02 | Architecture, brokers, contrôleurs et APIs | M01–M02 |
| T03 | Topics, partitions, offsets, réplication et KRaft | M01–M02 |
| T04 | Producteurs, consommateurs, groupes et livraison | M03–M04 |
| T05 | Sérialisation, Avro et Schema Registry | M05 |
| T06 | Kafka Connect et Kafka Streams | M06–M07 |
| T07 | Sécurité, exploitation, observabilité et dimensionnement | M08–M09 |

[Accéder aux cours théoriques](theorie/README.md)

## Parcours Practice
| Module | Compétence | Durée |
|---|---|---:|
| M00 | Préparer l'environnement | 1 h 30 |
| M01 | Fondamentaux, architecture, KRaft | 3 h |
| M02 | Administration et opérations | 3 h |
| M03 | Producteurs Python | 3 h 30 |
| M04 | Consommateurs et groupes | 3 h 30 |
| M05 | Avro et Schema Registry | 3 h |
| M06 | Traitement de flux et Kafka Streams | 4 h |
| M07 | Kafka Connect | 3 h |
| M08 | Fiabilité, performances et dépannage | 3 h |
| M09 | Projet Retail Real-Time Intelligence | 5 h |

[Guide et index des laboratoires](labs/README.md)

## Cas fil rouge
Une marketplace traite commandes, paiements, stocks et activités clients. Topics principaux : `retail.orders`, `retail.payments`, `retail.inventory`, `retail.customer-events`, `retail.orders-enriched`, `retail.orders.dlq`.

## Démarrage sur Ubuntu
```bash
cp .env.example .env
# Remplacer le jeton Jupyter dans .env
docker compose up -d --build
docker compose ps
bash scripts/validate-course.sh
```
- Portainer : https://localhost:9443
- Kafka UI : http://localhost:8080
- JupyterLab : http://localhost:8888
- Kafka depuis l'hôte : localhost:9092
- Kafka depuis les conteneurs : kafka:29092

Voir [installation](docs/installation.md) avant la première exécution.

## Précisions techniques indispensables
- Kafka 4.0 utilise KRaft, sans ZooKeeper.
- Le Compose de base est mono-broker : pas de réplication ni HA.
- La réplication se teste avec le Compose multi-nœuds dédié à M02.
- Kafka Streams est une bibliothèque Java ; le pipeline Python consume-transform-produce n'est pas Kafka Streams.
- Apicurio et les sérialiseurs Confluent ne sont pas automatiquement interchangeables : vérifier API, wire format et client.
- Les plugins Kafka Connect doivent être inventoriés sur le worker avant de concevoir le TP.
- Exactly-once Kafka ne rend pas automatiquement atomiques les écritures vers des systèmes externes.
- Portainer administre le moteur Docker via son socket : accès réservé à l'administrateur de la VM, non exposé sur Internet.
- Environnement pédagogique uniquement, pas production-ready.

## Évaluation
Quiz 20 %, TP 40 %, capstone 40 %. La correction valorise les preuves et la qualité du raisonnement, pas seulement l'exécution.

## Ressources
- [Guide autonomie](theorie/guide-autonomie.md)
- [Glossaire](theorie/glossaire.md)
- [Quiz final](evaluations/quiz-final.md)
- [Grille pratique](evaluations/grille-evaluation-pratique.md)
- [Atelier transversal](labs/atelier-raisonnement-kafka.md)
- [Versions de référence](VERSIONS.md)

Les SVG du dépôt sont des créations DATA2AI. Ce cours est indépendant de l'Apache Software Foundation, Confluent et Linux Foundation.
