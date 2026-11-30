# M04 — Consommateurs, groupes et offsets

**Durée :** 3 h 30 — **Mission :** consommer les commandes et gérer la progression.

## TP guidé
- Exécuter le consommateur fourni.
- Lancer deux consommateurs avec le même group.id.
- Observer l'affectation des partitions et les membres du groupe.
- Créer un second groupe et expliquer l'indépendance de lecture.
- Comparer commits automatiques et explicites.
- Redémarrer un consommateur et examiner la reprise.
- Démontrer pourquoi un traitement suivi d'un échec avant commit peut produire un doublon.

## Défi
Simuler une panne entre traitement métier et commit d'offset. Proposer un traitement idempotent.

## Validation
Expliquer affectation, rebalancing, offsets committés et sémantique au moins une fois.
