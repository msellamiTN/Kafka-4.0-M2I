# M03 — Corrigé formateur — Producer Java

## Résultats attendus

- Même clé → même partition dans les limites du partitionneur et du nombre de partitions ; pas d'ordre global.
- `acks=all` attend les ISR actuels ; `min.insync.replicas` et RF déterminent les contraintes. RF=1 n'est pas trois copies.
- L'idempotence Kafka protège contre certains doublons de retries du producteur ; elle ne déduplique pas deux soumissions métier distinctes.
- `KafkaProducer.send()` est asynchrone ; callbacks et `flush/close` déterminent le résultat de livraison.
- Batching/compression arbitrent CPU, latence et réseau.

## Points de correction

Le code doit utiliser `KafkaProducer`, `ProducerRecord`, sérialiseurs explicites et callback de livraison. Les erreurs de callback sont comptabilisées. Les événements possèdent un `event_id` et une clé Kafka alignée sur le besoin d'ordre, ici `order_id`.

## Barème indicatif /25

Code et fermeture propre (5), clé métier (5), callbacks/erreurs (5), mesure reproductible (5), analyse acks/idempotence/ISR (5).

## Erreurs bloquantes

Dire acks=all = trois copies quelle que soit RF ; confondre idempotence producteur et unicité métier ; benchmark sans environnement/volume/payload/répétitions ; affirmer ordre global.
