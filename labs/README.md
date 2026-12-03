# Guide des laboratoires

Suivre M00 à M09 dans l'ordre. Le parcours apprenant doit être réalisable sans intervention permanente du formateur. Chaque laboratoire suit la boucle **Comprendre → Préparer → Écrire/Configurer → Exécuter → Observer → Vérifier → Diagnostiquer → Pratiquer**.

| Module | Sujet | Durée | Guide détaillé |
|---|---|---:|---|
| M00 | Environnement | 1 h 30 | [Guide de préparation VM](M00-guide-visuel.md) · [Fiche](M00-environnement.md) |
| M01 | Fondamentaux et KRaft | 3 h | [Guide pas à pas](M01-guide-visuel.md) · [Journal apprenant](M01-journal.md) |
| M02 | Administration et opérations | 3 h | [Guide pas à pas](M02-guide-visuel.md) · [Journal apprenant](M02-journal.md) |
| M03 | Producteurs Python | 3 h 30 | [Guide pas à pas](M03-guide-visuel.md) · [Journal apprenant](M03-journal.md) |
| M04 | Consommateurs et groupes | 3 h 30 | [Guide pas à pas](M04-guide-visuel.md) · [Journal apprenant](M04-journal.md) |
| M05 | Avro et Schema Registry | 3 h | [Guide visuel](M05-guide-visuel.md) |
| M06 | Traitement de flux et Kafka Streams | 4 h | [Guide visuel](M06-guide-visuel.md) |
| M07 | Kafka Connect | 3 h | [Guide visuel](M07-guide-visuel.md) |
| M08 | Fiabilité, performances et dépannage | 3 h | [Guide visuel](M08-guide-visuel.md) |
| M09 | Projet Retail | 5 h | [Capstone](M09-guide-visuel.md) |

## Référentiel de qualité

Le [standard de qualité pédagogique](../docs/standard-qualite-pedagogique.md) définit les critères obligatoires de chaque module. La [matrice d’alignement](../docs/matrice-alignement-support-parcours.md) relie les slides du support source, les leçons, les laboratoires et les évaluations. Consulter également l’[audit du support Kafka 4.0](../docs/audit-support-apache-kafka-4.md) pour les différences de stack et les points techniques à approfondir.

## Standard de progression autonome

Chaque étape pratique doit préciser :
1. **Où travailler :** répertoire courant, terminal ou interface, fichier à créer/modifier.
2. **Quoi faire :** instructions numérotées et code complet lorsque l'apprenant doit écrire du code.
3. **Pourquoi :** explication des paramètres, fonctions et choix techniques.
4. **Comment exécuter :** commande exacte, variables et contexte réseau.
5. **Quoi observer :** sortie attendue, captures ou résultats UI ; les valeurs variables doivent être explicitement signalées.
6. **Comment vérifier :** assertions, commandes de contrôle et critères de réussite.
7. **Comment réparer :** symptômes, commandes de diagnostic, causes probables et solutions.
8. **Comment progresser :** exercice autonome, indices gradués et livrables/preuves.

Les figures doivent expliquer le concept ou l'action : architecture, séquence, flux d'exécution, résultat d'interface ou diagnostic. Elles ne doivent pas être purement décoratives.

## Méthode d'apprentissage

1. Reformuler le problème métier.
2. Écrire une prédiction avant les commandes.
3. Exécuter une seule étape à la fois.
4. Observer et conserver les preuves.
5. Comparer résultat et prédiction.
6. Diagnostiquer la cause et défendre un compromis.
7. Exécuter les tests d'acceptation et documenter les limites.

## Ressources modules

- M00 : [guide VM](M00-guide-visuel.md), [corrigés et grille formateur](../instructor/README.md).
- M01 : [guide pas à pas](M01-guide-visuel.md), [journal apprenant](M01-journal.md), [notebook](../notebooks/M01-fondamentaux-kafka.ipynb), [validation](../scripts/validate-m01.sh), corrigé dans `instructor/`.
- M02 : [guide pas à pas](M02-guide-visuel.md), [journal apprenant](M02-journal.md), [Compose 3 nœuds](m02/docker-compose.yml), [validation](../scripts/validate-m02.sh), corrigé dans `instructor/`.
- M03 : [guide pas à pas](M03-guide-visuel.md), [journal apprenant](M03-journal.md), [producteur Python](../src/producers/orders_producer.py), [validation](../scripts/validate-m03.sh), corrigé dans `instructor/`.
- M04 : [guide pas à pas](M04-guide-visuel.md), [journal apprenant](M04-journal.md), [consommateur Python](../src/consumers/orders_consumer.py), [validation](../scripts/validate-m04.sh), corrigé dans `instructor/`.
- M05–M09 : guides visuels liés dans le tableau ; corrigés correspondants dans `instructor/`.

## Atelier transversal

[L'atelier raisonnement Kafka](atelier-raisonnement-kafka.md) couvre partitionnement/ordre, rejeu/idempotence, consumer lag, évolution de schéma et disponibilité multi-brokers. La [grille d'évaluation](../evaluations/grille-evaluation-pratique.md) mesure cadrage, prédiction, expérimentation, observation, diagnostic, décision, validation et communication.

**Important :** le Compose de base est mono-broker. Les expériences de réplication et failover utilisent exclusivement le Compose M02. Un guide n'est déclaré testé que lorsque les commandes ont été réellement exécutées dans l'environnement cible ; sinon, son statut doit rester explicite.
