# M01 — Corrigé formateur

> Document formateur : ne pas distribuer avant la remise du défi.

## Résultats attendus
- retail.orders contient trois partitions et RF=1 dans le Compose mono-broker.
- Les événements de même clé sont normalement routés vers la même partition avec le partitionneur par défaut du client utilisé. Le numéro précis de partition n'est pas à imposer : il dépend du partitionneur et de sa configuration.
- Les offsets sont croissants dans chaque partition ; ils ne constituent pas une séquence globale commune aux trois partitions.
- Le processus Kafka du Compose joue broker et controller. Le quorum est mono-nœud et n'offre aucune tolérance à la perte de ce nœud.

## Points de correction
1. **Clé** : order_id convient pour ordonner les événements d'une commande. Pour les paiements, payment_id peut convenir si l'ordre requis est par paiement ; si l'ordre doit suivre la commande, conserver order_id.
2. **Inventory** : la clé dépend de la règle métier. sku ordonne les mouvements d'un produit ; warehouse_id:sku peut isoler les stocks par entrepôt.
3. **Partitions** : aucun chiffre optimal ne peut être déduit du seul énoncé. L'apprenant doit expliciter débit, taille des messages, concurrence, latence, nombre de consommateurs et croissance.
4. **Rétention** : choisir selon obligation d'audit, rejeu, coût et sens métier. La compaction convient aux états courants indexés par clé, pas à un historique immuable complet.
5. **KRaft** : distinguer contrôleur et broker même lorsqu'ils cohabitent dans un processus.

## Erreurs conceptuelles bloquantes
- Dire qu'un topic possède un offset global unique.
- Promettre un ordre entre partitions.
- Déduire la haute disponibilité d'un broker unique.
- Confondre compaction et rétention temporelle.
- Présenter le numéro de partition comme stable si le nombre de partitions change ou si le partitionneur évolue.

## Questions orales de transfert
- Que se passe-t-il si le nombre de partitions passe de 3 à 6 et que l'on conserve le même partitionneur par défaut ?
- Comment prouveriez-vous qu'une clé chaude crée un déséquilibre ?
- Quelles données demanderiez-vous avant de fixer le nombre de partitions en production ?

## Critères de réussite
L'apprenant explique le trajet record → partition → offset, utilise une clé cohérente avec la contrainte d'ordre métier, interprète les sorties réelles et reconnaît les limites du lab.
