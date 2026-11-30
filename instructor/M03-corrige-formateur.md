# M03 — Corrigé formateur

## Résultats attendus
- Même clé → même partition dans le cadre du partitionneur et du nombre de partitions considérés ; aucun ordre global.
- acks=all attend les ISR courants ; min.insync.replicas et RF déterminent les contraintes. RF=1 n'est pas trois copies.
- Idempotence Kafka protège contre certains doublons de retries du producteur, pas contre deux soumissions métier distinctes.
- poll sert les callbacks ; flush attend les messages en attente jusqu'au timeout.
- Batching/compression arbitrent CPU, latence et réseau.

## Barème indicatif /25
Code sans abandon silencieux (5), clé métier (5), callbacks/erreurs (5), mesure reproductible (5), analyse acks/idempotence/ISR (5).

## Erreurs bloquantes
Dire acks=all = trois copies quelle que soit RF ; confondre idempotence producteur et unicité métier ; benchmark sans environnement/volume/payload/répétitions ; affirmer ordre global.

## Questions orales
Que devient la garantie si ISR descend sous min ISR ? Pourquoi la clé est-elle un choix métier ? Que mesurer si débit augmente mais latence p99 se dégrade ?
