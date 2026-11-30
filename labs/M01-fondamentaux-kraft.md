# M01 — Fondamentaux Kafka et KRaft

**Durée :** 3 h — **Mission :** comprendre le journal distribué qui transporte les événements de la marketplace.

## Parcours guidé

Suivez le [laboratoire pas à pas](M01-guide-visuel.md) dans l'ordre. Il détaille la préparation de l'environnement, les commandes, les explications, les sorties à observer, les validations, le dépannage et le défi autonome.

1. Préparer Docker Compose et démarrer les services.
2. Créer et décrire le topic `retail.orders`.
3. Produire des événements avec une clé métier.
4. Lire les événements et interpréter partitions et offsets.
5. Inspecter le quorum KRaft et les paramètres de rétention.
6. Exécuter le script de validation.
7. Compléter le défi et le journal de laboratoire.

## Ressources pratiques

- [Notebook expérimental](../notebooks/M01-fondamentaux-kafka.ipynb)
- [Journal apprenant à compléter](M01-journal.md)
- [Script de validation](../scripts/validate-m01.sh)
- [Figure — routage record → partition](../assets/diagrams/m01-record-routing.svg)
- [Figure — rôles KRaft](../assets/diagrams/m01-kraft-roles.svg)

## Compétences évaluées

Décrire broker, topic, partition, record, clé, offset, segment, rétention, réplication et rôle de KRaft. Expliquer la portée de l'ordre et les limites du cluster mono-broker.

> Le corrigé détaillé est réservé au formateur : `instructor/M01-corrige-formateur.md`.
