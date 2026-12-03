# Archive historique — piste Python

Fichier initial du parcours multi-langage antérieur à la décision Java-first.

Il est conservé à titre d'historique et n'est pas utilisé par la piste pédagogique actuelle.

Source originale : `labs/M03-producteurs-python.md` sur la branche main avant bascule.

~~~text
# M03 — Producer Java natif

**Durée :** 3 h 30 — **Mission :** publier les événements de commande avec une clé métier, des garanties explicites et des mesures reproductibles.

➡️ [Ouvrir le guide visuel complet M03](M03-guide-visuel.md)  
➡️ [Projet Maven Java](../java/producer-basic/)

## Parcours

1. Créer `retail.orders` (3 partitions) et construire le projet `java/producer-basic`.
2. Exécuter les tests JUnit.
3. Produire des événements avec `KafkaProducer` et observer clés, partitions, offsets et callbacks.
4. Comparer acks, idempotence, batching, linger et compression.
5. Produire 10 000 événements et rédiger un rapport de mesure.

**Prérequis :** JDK 21, Maven et Compose local. Le broker local est mono-nœud ; il ne permet pas de prouver la réplication.

**Corrigé formateur :** `instructor/M03-corrige-formateur.md`.

~~~
