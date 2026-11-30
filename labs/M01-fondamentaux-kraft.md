# M01 — Fondamentaux Kafka et KRaft

**Durée :** 3 h — **Mission :** comprendre le journal distribué qui transporte les événements de la marketplace.

## Compétences
Décrire broker, topic, partition, record, clé, offset, segment, rétention, réplication et rôle de KRaft.

## TP guidé
1. Créer `retail.orders` avec trois partitions.
2. Produire des événements avec clé puis sans clé.
3. Lire les événements depuis le début et examiner partition et offset.
4. Décrire l'influence de la clé sur le choix de partition.
5. Inspecter les métadonnées et la configuration KRaft.
6. Comparer rétention temporelle et rétention par taille.

## Défi
Créer `retail.payments` et `retail.inventory`. Justifier partitions et clé au regard des contraintes d'ordre métier.

## Questions
Pourquoi un offset est-il propre à une partition ? Quelle garantie d'ordre Kafka fournit-il ? Quel est le rôle de KRaft ?

## Preuves
Commandes, description des topics et note d'architecture.


## Parcours M01 enrichi

- [Guide visuel et TP détaillé](M01-guide-visuel.md)
- [Notebook expérimental](../notebooks/M01-fondamentaux-kafka.ipynb)
- [Corrigé formateur](../instructor/M01-corrige-formateur.md) — réservé aux formateurs
- [Script de validation](../scripts/validate-m01.sh)

Figures : [routage record → partition](../assets/diagrams/m01-record-routing.svg) · [rôles KRaft](../assets/diagrams/m01-kraft-roles.svg).
