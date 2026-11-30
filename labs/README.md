# Guide des laboratoires

Suivre M00 à M09 dans l'ordre. Chaque module guide l'apprenant par une mission, des prédictions, des expériences, des diagnostics et des preuves attendues. Les corrigés sont séparés dans `instructor/`.

| Module | Sujet | Durée | Guide détaillé |
|---|---|---:|---|
| M00 | Environnement | 1 h 30 | [Guide de préparation VM](M00-guide-visuel.md) · [Fiche](M00-environnement.md) |
| M01 | Fondamentaux et KRaft | 3 h | [Guide visuel](M01-guide-visuel.md) |
| M02 | Administration et opérations | 3 h | [Guide visuel](M02-guide-visuel.md) |
| M03 | Producteurs Python | 3 h 30 | [Guide visuel](M03-guide-visuel.md) |
| M04 | Consommateurs et groupes | 3 h 30 | [Guide visuel](M04-guide-visuel.md) |
| M05 | Avro et Schema Registry | 3 h | [Guide visuel](M05-guide-visuel.md) |
| M06 | Traitement de flux et Kafka Streams | 4 h | [Guide visuel](M06-guide-visuel.md) |
| M07 | Kafka Connect | 3 h | [Guide visuel](M07-guide-visuel.md) |
| M08 | Fiabilité, performances et dépannage | 3 h | [Guide visuel](M08-guide-visuel.md) |
| M09 | Projet Retail | 5 h | [Capstone](M09-guide-visuel.md) |

## Méthode d'apprentissage
1. Reformuler le problème métier.
2. Écrire une prédiction avant les commandes.
3. Observer et conserver les preuves.
4. Comparer résultat et prédiction.
5. Diagnostiquer la cause et défendre un compromis.
6. Exécuter les tests d'acceptation et documenter les limites.

## Modules pilotes et ressources
- M00 : [guide VM](M00-guide-visuel.md), [corrigés et grille formateur](../instructor/README.md).
- M01 : [guide](M01-guide-visuel.md), [notebook](../notebooks/M01-fondamentaux-kafka.ipynb), [validation](../scripts/validate-m01.sh), corrigé dans `instructor/`.
- M02 : [guide](M02-guide-visuel.md), [Compose 3 nœuds](m02/docker-compose.yml), [validation](../scripts/validate-m02.sh), corrigé dans `instructor/`.
- M03–M09 : guides visuels liés dans le tableau ; corrigés correspondants dans `instructor/`.

## Atelier transversal
[L'atelier raisonnement Kafka](atelier-raisonnement-kafka.md) couvre partitionnement/ordre, rejeu/idempotence, consumer lag, évolution de schéma et disponibilité multi-brokers. La [grille d'évaluation](../evaluations/grille-evaluation-pratique.md) mesure cadrage, prédiction, expérimentation, observation, diagnostic, décision, validation et communication.

**Important :** le Compose de base est mono-broker. Les expériences de réplication et failover utilisent exclusivement le Compose M02.
