# Standard pédagogique des laboratoires

## Principe

Chaque laboratoire est une mission d'ingénierie. L'apprenant doit comprendre le besoin, prédire le comportement, expérimenter, diagnostiquer, décider et prouver. Le but n'est pas de recopier une suite de commandes.

## Cycle obligatoire

1. **Cadrer** : mission métier, contraintes, critères d'acceptation.
2. **Prédire** : écrire le résultat attendu avant exécution.
3. **Observer** : examiner l'état initial, les logs, les offsets et les métriques disponibles.
4. **Expérimenter** : modifier une variable à la fois.
5. **Expliquer** : comparer prédiction et résultat, distinguer faits et hypothèses.
6. **Décider** : comparer les options et expliciter les compromis.
7. **Valider** : exécuter des tests reproductibles, y compris un cas limite.
8. **Dépanner** : symptôme → hypothèses → vérifications → cause → correction.
9. **Prouver** : fournir sorties, assertions, schémas et limites.

## Structure d'une fiche TP

- Mission métier et scénario réaliste.
- Objectifs mesurables.
- Architecture et responsabilités des composants.
- Prérequis, versions et état initial.
- Concepts nécessaires, sans noyer le TP dans la théorie.
- Exploration guidée avec prédictions.
- Construction progressive.
- Défi autonome sans procédure pas-à-pas.
- Indices gradués, révélés uniquement si nécessaire.
- Tests d'acceptation et preuves attendues.
- Dépannage fondé sur les symptômes.
- Variante de transfert qui change une contrainte.

## Design des activités

Chaque module doit inclure au minimum :
- une activité **Predict before run** ;
- une expérience de comparaison ou de configuration ;
- un incident à diagnostiquer ;
- une décision technique à justifier ;
- un défi autonome et une preuve reproductible.

Les solutions détaillées sont séparées des instructions apprenant. Les validations indiquent ce qui a été testé, le résultat attendu, le résultat observé et l'action suivante en cas d'échec.

## Progression

- Niveau 1 : exécuter et expliquer.
- Niveau 2 : modifier et prédire.
- Niveau 3 : diagnostiquer avec des preuves.
- Niveau 4 : concevoir sous contraintes.
- Niveau 5 : défendre les compromis et les limites.

Consulter [le design pédagogique pratique](design-pedagogique-pratique.md), [l'atelier transversal](../labs/atelier-raisonnement-kafka.md) et [la grille d'évaluation](../evaluations/grille-evaluation-pratique.md).

## Exactitude technique

- Le Compose de base est mono-broker : il ne valide pas réplication, failover ou haute disponibilité.
- Kafka Streams est une bibliothèque Java ; un client Python consume-transform-produce n'est pas Kafka Streams.
- L'ordre Kafka est garanti dans une partition, pas globalement entre toutes les partitions.
- L'exactly-once Kafka ne garantit pas automatiquement l'atomicité d'effets externes.
- Toute conclusion de performance doit préciser la charge et les paramètres de l'expérience.
