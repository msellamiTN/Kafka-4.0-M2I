# Design pédagogique — apprendre à raisonner comme un ingénieur Kafka

## Intention

Ce parcours ne vise pas la mémorisation de commandes. Il vise la capacité à concevoir, expliquer, observer et dépanner un système événementiel. Chaque activité doit produire une décision argumentée et une preuve vérifiable.

## Le cycle de raisonnement obligatoire

1. **Cadrer** — reformuler le besoin métier, les contraintes et les critères de succès.
2. **Prédire** — écrire ce qui devrait se passer avant d'exécuter une commande ou de modifier la configuration.
3. **Expérimenter** — ne changer qu'une variable à la fois et conserver le contexte de l'essai.
4. **Observer** — collecter sorties CLI, logs, offsets, métriques et événements réellement produits.
5. **Expliquer** — relier l'observation au modèle Kafka ; distinguer fait, hypothèse et interprétation.
6. **Décider** — comparer au moins deux options et expliciter les compromis.
7. **Prouver** — fournir un test reproductible, une preuve et une limite connue.

> Règle d'or : une commande exécutée n'est pas une compétence démontrée. La compétence est démontrée lorsque l'apprenant peut prévoir, expliquer et reproduire le résultat.

## Structure standard d'une séance

| Phase | Travail apprenant | Trace attendue |
|---|---|---|
| Situation | Lire un ticket métier ou incident | Reformulation du problème |
| Diagnostic initial | Lister les faits connus et inconnus | Tableau faits / hypothèses |
| Prédiction | Décrire le résultat attendu | Prédiction écrite avant exécution |
| Exploration | Exécuter une expérience ciblée | Commandes et sorties |
| Analyse | Comparer prévu / observé | Explication causale |
| Décision | Choisir une solution et en écarter une autre | ADR court (décision d'architecture) |
| Validation | Tester le comportement nominal et un cas limite | Assertions et preuves |
| Transfert | Résoudre une variante sans tutoriel | Défi autonome |

## Les cinq familles d'activités

- **Predict before run** : annoncer l'affectation attendue, l'ordre, l'offset ou le résultat d'une configuration.
- **Break and repair** : introduire une panne contrôlée, observer le symptôme, isoler la cause, réparer.
- **Design trade-off** : comparer partitionnement, clés, rétention, acks, sérialisation ou stratégie de reprise.
- **Read the evidence** : interpréter logs, métriques, consumer lag, offsets et états de connecteurs.
- **Explain to a teammate** : produire un schéma annoté, un runbook ou une explication courte et précise.

## Progression de difficulté

- **Niveau 1 — Exécuter** : suivre un protocole et expliquer chaque commande.
- **Niveau 2 — Modifier** : changer un paramètre et prédire l'effet.
- **Niveau 3 — Diagnostiquer** : résoudre un symptôme avec des preuves.
- **Niveau 4 — Concevoir** : proposer une solution sous contraintes.
- **Niveau 5 — Défendre** : justifier les compromis, limites et critères de mise en production.

## Gabarit obligatoire d'un défi

Chaque défi doit préciser :
- Contexte métier et incident observable.
- Objectif mesurable et contraintes.
- État initial reproductible.
- Questions de prédiction avant exécution.
- Indices gradués (indice 1 : concept ; indice 2 : zone à inspecter ; indice 3 : commande à consulter).
- Tâches sans procédure pas-à-pas.
- Tests d'acceptation objectifs.
- Preuves à remettre.
- Variante de transfert.
- Limites de l'environnement pédagogique.

## Règles de qualité technique

- Ne jamais conclure à la haute disponibilité à partir du Compose mono-broker.
- Ne pas présenter un script Python consume-transform-produce comme Kafka Streams.
- Distinguer ordre par partition et ordre global.
- Distinguer idempotence producteur, transactions Kafka et idempotence métier externe.
- Distinguer rétention temporelle/taille et compaction par clé.
- Toute expérience de réplication/ISR/failover doit utiliser une topologie multi-brokers explicitement identifiée.
- Toute mesure de performance doit préciser charge, durée, taille de message, partitions, consommateurs et environnement.

## Évaluation orientée raisonnement

La correction valorise autant la qualité du diagnostic que le résultat final. Une solution qui fonctionne mais dont le comportement n'est pas expliqué ne peut obtenir tous les points. Une réponse honnête qui identifie une limite de l'environnement vaut mieux qu'une affirmation non démontrée.
