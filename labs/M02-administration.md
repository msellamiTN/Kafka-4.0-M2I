# M02 — Administration et exploitation

**Durée :** 3 h — **Mission :** administrer les topics et diagnostiquer le broker.

## TP guidé
- Créer, décrire, modifier et supprimer un topic de test avec `kafka-topics.sh`.
- Inspecter rétention et cleanup policy.
- Lire les configurations broker/topic avec `kafka-configs.sh`.
- Inspecter consumer groups et offsets validés.
- Lire les logs de démarrage, contrôleur et listeners.

## Extension réplication
Le Compose par défaut contient un seul broker et un facteur de réplication de 1. Pour démontrer la réplication, déployer un laboratoire KRaft distinct à trois brokers avec IDs, quorum voters, listeners et volumes séparés. Créer un topic RF=3 et min ISR=2, arrêter un broker et observer leader/ISR. Ne jamais inférer la haute disponibilité du mono-broker.

## Défi
Rédiger un runbook pour un topic dont l'empreinte de rétention augmente rapidement.


## Parcours M02 enrichi

- [Guide visuel et TP détaillé](M02-guide-visuel.md)
- [Compose dédié à trois nœuds KRaft](m02/docker-compose.yml)
- [Corrigé formateur](../instructor/M02-corrige-formateur.md) — réservé aux formateurs
- [Script de validation](../scripts/validate-m02.sh)
- [Figure réplication et ISR](../assets/diagrams/replication-isr.svg)

Le Compose multi-nœuds est séparé du Compose principal pour éviter toute confusion entre le laboratoire mono-broker et l'expérience de réplication.
