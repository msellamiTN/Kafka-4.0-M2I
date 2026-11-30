# M03 — Producteurs Kafka avec Python

**Durée :** 3 h 30 — **Mission :** publier les événements de commande avec une clé métier, des garanties explicites et des mesures reproductibles.

➡️ [Ouvrir le guide visuel complet M03](M03-guide-visuel.md)

## Parcours
1. Créer `retail.orders` (3 partitions) et exécuter `src/producers/orders_producer.py`.
2. Observer clés, partitions, offsets et callbacks.
3. Comparer acks, idempotence, batching, linger et compression.
4. Produire 10 000 événements et rédiger un rapport de mesure.

**Pré-requis :** Compose de base actif, dépendances Python installées. Le broker de base est mono-nœud ; il ne permet pas de prouver la réplication.

**Corrigé formateur :** `instructor/M03-corrige-formateur.md`.
