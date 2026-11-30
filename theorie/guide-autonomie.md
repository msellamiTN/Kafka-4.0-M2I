# Guide de l'apprenant — parcours autonome Kafka 4.0

## Finalité
Ce cours transforme les fondamentaux Kafka en compétences vérifiables. Il s'adresse aux développeurs, ingénieurs data et architectes connaissant les bases Linux et Python. Environnement : Ubuntu, Docker Engine, Docker Compose, Python et JupyterLab.

## Résultats d'apprentissage
À la fin, vous saurez expliquer l'architecture Kafka 4.0/KRaft, concevoir topics/partitions/keys, développer producers et consumers Python, gérer offsets et consumer groups, appliquer des contrats Avro, distinguer Connect et Streams, raisonner sur la livraison et diagnostiquer un pipeline.

## Parcours indicatif — 30 h 30
| Phase | Travail | Durée |
|---|---|---:|
| M00 | Préparer l'environnement et vérifier les versions | 1 h 30 |
| T01–T03 + M01–M02 | Event streaming, architecture, topics et KRaft | 5 h |
| T04 + M03–M04 | Producers, consumers, offsets et groupes | 6 h |
| T05 + M05 | Contrats, Avro et Schema Registry | 3 h |
| T06 + M06–M07 | Kafka Streams et Connect | 7 h |
| T07 + M08 | Sécurité, observabilité et dépannage | 3 h |
| M09 | Projet intégrateur et évaluation | 5 h |

## Méthode d'étude Learn → Observe → Predict → Practice → Validate
1. Lire les objectifs et le cours (20–35 min).
2. Étudier le diagramme et le redessiner de mémoire (10 min).
3. Répondre aux questions avant d'exécuter (5–10 min).
4. Réaliser le laboratoire correspondant (30–90 min).
5. Exécuter les validations et conserver les preuves (10–20 min).
6. Consigner les erreurs, hypothèses et apprentissages (5 min).

Ne passez pas à la suite si vous ne pouvez pas expliquer la figure centrale. Modifiez une variable à la fois et prédisez l'effet avant de relancer l'expérience.

## Évaluation
Quiz de concepts : 20 %. Laboratoires : 40 %. Projet intégrateur : 40 %. Seuil recommandé : 70 %, avec reprise obligatoire des notions de partitionnement, réplication, garanties de livraison et limites mono-broker.

## Projet Retail Real-Time Intelligence
Construire un pipeline Orders / Payments / Inventory : production d'événements, validation de schémas, consommation en groupe, enrichissement, intégration externe, rejeu, gestion des doublons et runbook. Livrables : diagramme, code/configurations, preuves d'exécution, analyse de risques et démonstration.

## Limites du laboratoire
Le Compose mono-broker facilite le démarrage mais ne démontre ni réplication, ni haute disponibilité, ni basculement. Un laboratoire multi-brokers distinct est nécessaire. Kafka Streams est une bibliothèque Java ; le traitement Python consume-transform-produce est un exercice de client Kafka, pas Kafka Streams. Ne versionnez jamais de secrets réels.
