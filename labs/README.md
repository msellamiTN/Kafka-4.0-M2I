# Guide des laboratoires

Suivre les modules M00 à M09 dans l'ordre. Chaque fiche décrit une compétence, une mission et des preuves attendues. Le parcours est conçu pour développer le raisonnement d'ingénierie, pas seulement l'exécution de commandes.

| Module | Sujet | Durée |
|---|---|---:|
| M00 | Environnement | 1 h 30 |
| M01 | Fondamentaux et KRaft | 3 h |
| M02 | Administration et opérations | 3 h |
| M03 | Producteurs Python | 3 h 30 |
| M04 | Consommateurs et groupes | 3 h 30 |
| M05 | Avro et Schema Registry | 3 h |
| M06 | Kafka Streams et traitement | 4 h |
| M07 | Kafka Connect | 3 h |
| M08 | Fiabilité et dépannage | 3 h |
| M09 | Projet Retail | 5 h |

## Comment travailler chaque module

1. Lire la mission et reformuler le problème métier.
2. Écrire une prédiction avant d'exécuter les commandes.
3. Observer le système et conserver les sorties utiles.
4. Comparer le résultat à la prédiction.
5. Expliquer la cause, choisir une solution et justifier les compromis.
6. Exécuter les tests d'acceptation et documenter les limites.

## Atelier de raisonnement transversal

[L'atelier raisonnement Kafka](atelier-raisonnement-kafka.md) propose cinq missions ouvertes : partitionnement et ordre, rejeu et idempotence, diagnostic du consumer lag, évolution de schéma, et disponibilité multi-brokers.

La [grille d'évaluation pratique](../evaluations/grille-evaluation-pratique.md) mesure le cadrage, la prédiction, l'expérimentation, l'observation, le diagnostic, la décision, la validation et la communication.

**Important :** le Compose de base est mono-broker. Les expériences de réplication et de failover nécessitent une topologie multi-brokers distincte.


## Module pilote M01

Le module M01 dispose désormais d'un [guide visuel pas-à-pas](M01-guide-visuel.md), d'un [notebook expérimental](../notebooks/M01-fondamentaux-kafka.ipynb), de figures originales intégrées, d'un [script de validation](../scripts/validate-m01.sh) et d'un corrigé formateur séparé dans `instructor/`.


## Module M02 — administration et exploitation

Le [guide visuel M02](M02-guide-visuel.md) couvre le cycle de vie des topics, les configurations, consumer groups, logs, KRaft, ISR et une expérience de panne sur trois nœuds. Le laboratoire multi-brokers est indépendant du Compose principal.
