# M02 — Administration et exploitation

**Durée :** 3 h — **Mission :** administrer les topics, lire les consumer groups et diagnostiquer le broker, puis observer la réplication sur un cluster pédagogique à trois nœuds.

## Parcours guidé

Suivez le [laboratoire M02 pas à pas](M02-guide-visuel.md) dans l'ordre. Il indique les environnements à utiliser, les commandes, leur contexte réseau, les résultats à relever, les diagnostics et les preuves attendues.

1. Administrer un topic sandbox et augmenter ses partitions.
2. Lire, modifier temporairement et retirer une surcharge de configuration.
3. Produire/consommer des messages et inspecter les offsets d'un groupe.
4. Construire un diagnostic basé sur les faits, hypothèses et tests discriminants.
5. Arrêter le Compose principal et démarrer le cluster M02 dédié.
6. Inspecter le quorum KRaft et créer un topic RF=3 / min ISR=2.
7. Produire avec acks=all, arrêter un broker, observer l'ISR et restaurer le cluster.
8. Compléter le runbook et le [journal apprenant](M02-journal.md).

## Ressources pratiques

- [Guide complet pas à pas](M02-guide-visuel.md)
- [Journal apprenant à compléter](M02-journal.md)
- [Compose pédagogique trois nœuds](m02/docker-compose.yml)
- [Script de validation](../scripts/validate-m02.sh)
- [Figure réplication et ISR](../assets/diagrams/replication-isr.svg)
- [Corrigé formateur](../instructor/M02-corrige-formateur.md) — ne pas distribuer avant l'évaluation.

## Compétences évaluées

Créer et administrer des topics ; distinguer configurations héritées et surcharges ; interpréter CURRENT-OFFSET, LOG-END-OFFSET et LAG ; diagnostiquer avec des preuves ; expliquer RF, leader, replicas, ISR, acks=all et min.insync.replicas ; décrire les limites de la topologie pédagogique combinée.

> Le Compose principal est mono-broker. Les expériences de réplication et de panne contrôlée utilisent exclusivement le Compose M02. Les résultats doivent être mesurés sur le cluster, jamais copiés depuis une sortie d'exemple.
