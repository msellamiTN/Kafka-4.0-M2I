# M03 — Producteurs Kafka avec Python

**Durée :** 3 h 30 — **Mission :** publier de manière contrôlée les événements de commande.

## TP guidé
1. Créer le topic avant publication.
2. Exécuter `src/producers/orders_producer.py`.
3. Inspecter clés, valeurs, partitions et offsets dans Kafka UI.
4. Modifier la clé et interpréter la distribution.
5. Étudier `acks=0`, `acks=1`, `acks=all`.
6. Mesurer l'effet de `linger.ms`, batching et compression dans un test contrôlé.
7. Implémenter callbacks, erreurs et stratégie de retry bornée.

## Défi
Produire 10 000 événements ; rapporter débit, erreurs, distribution par partition et conditions du test.

## Validation
Aucun abandon silencieux ; `flush` termine ; la clé correspond à l'identifiant de commande.
