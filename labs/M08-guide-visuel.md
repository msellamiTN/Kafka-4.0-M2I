# M08 — Fiabilité, performances et dépannage

> Méthode : cadrer → mesurer → hypothèses → isoler une variable → tester → comparer → remédier → vérifier.

![Acks](../assets/diagrams/producer-acks.svg)

## 1. Baseline
Collectez débit entrée/sortie, lag par partition, erreurs/retries, latence, CPU/mémoire/disque/réseau, nombre de partitions/membres et ISR. Un lag total instantané ne suffit pas : regardez sa tendance et sa distribution.

## 2. Arbre de diagnostic du lag
1. Toutes les partitions ou une seule ?
2. Débit producteur a-t-il augmenté ?
3. Consommateur vivant/stable ?
4. Traitement métier lent ou bloqué ?
5. Rebalances fréquents ?
6. Partition chaude, clé déséquilibrée ou système aval limité ?
7. Erreurs de désérialisation/retries ?

N'ajoutez pas de consommateurs avant de vérifier le nombre de partitions et la capacité aval.

## 3. Fiabilité
Comparez acks=1 et acks=all sur M02, pas uniquement mono-broker. Idempotence protège contre certains doublons de retry producteur, pas contre deux soumissions métier. Durabilité dépend de RF et min ISR. L'ordre est par partition ; ajouter des partitions peut changer le routage par clé.

## 4. Exactly-once
Les transactions Kafka peuvent inclure écritures Kafka et offsets selon le mode/configuration. Elles ne rendent pas automatiquement transactionnelle une base SQL, API REST ou système de paiement externe.

## 5. Laboratoire de panne
Sur M02, arrêtez un broker, observez leader/ISR et testez acks/min ISR. Ne coupez pas deux nœuds combinés broker/controller dans cette expérience initiale : le quorum de contrôleurs peut être perdu.

## 6. Défi
Lag croissant depuis 15 minutes ; partition 2 huit fois plus chargée. Formulez trois hypothèses, mesures discriminantes et remédiation sans perdre l'ordre par commande.

## Runbook
Impact, début, symptômes, métriques, hypothèses, commandes d'observation, action immédiate, cause racine, prévention, preuve de rétablissement, risque résiduel.

## Preuves
Baseline, lag par partition, logs, arbre de diagnostic, test avant/après et runbook.
