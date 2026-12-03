# M06 — Kafka Streams en Java : topologies, état et fenêtres

**Durée cible : 4 h** · **Dépendance :** `org.apache.kafka:kafka-streams:4.0.0`

## Objectifs

Construire une topologie Java, distinguer KStream/KTable, opérations stateless/stateful, event time/processing time, fenêtres, grace period, repartitionnement, state stores et garanties de traitement.

## Environnement

JDK 21, Maven, broker Kafka 4.0.0. Créer le topic `retail.orders` et produire des événements conformes au catalogue. Le topic de sortie du lab est `retail.customer-sales-5m`.

## Architecture logique

```mermaid
flowchart LR
 I[retail.orders] --> S[Source KStream]
 S --> V[Validation]
 V --> K[Re-key by customer_id]
 K --> W[Windowed aggregate 5m]
 W --> ST[State Store]
 W --> O[retail.customer-sales-5m]
```

## Concepts

- KStream : chaque record représente un événement.
- KTable : représentation d'un état matérialisé par clé.
- Stateless : filter/map/mapValues.
- Stateful : aggregate/count/join.
- Event time : temps métier porté par l'événement.
- Processing time : horloge de l'application.
- Grace period : délai accepté pour les événements tardifs dans une fenêtre.
- Changelog : topic Kafka utilisé pour reconstruire l'état local.

## Mission

Lire `OrderCreated`, convertir le montant en centimes, agréger par client dans des fenêtres tumbling de cinq minutes et publier les mises à jour dans le topic de sortie. La clé d'origine peut être `order_id` ; l'agrégation par `customer_id` impose un changement de clé et donc un repartitionnement.

## Implémentation pédagogique

Le code exécutable se trouve sous `streams-java/`. Le parser doit être aligné sur le contrat et le timestamp extractor sur le champ `event_time`. Le squelette regex n'est pas un parseur JSON robuste ; la version finale doit utiliser Jackson et être couverte par tests.

## TopologyTestDriver

Écrire des tests déterministes qui :
1. injectent plusieurs commandes d'un même client ;
2. vérifient la somme en centimes ;
3. injectent deux clients différents ;
4. vérifient les fenêtres distinctes ;
5. testent un événement tardif avant/après grace period ;
6. testent un payload invalide.

Comparer les sorties à un oracle Java indépendant, pas à la même fonction de calcul que la topologie.

## Exactly-once

Kafka Streams propose une garantie exactly-once configurable pour les opérations Kafka intégrées à son modèle transactionnel. Une requête HTTP ou une écriture SQL exécutée dans une fonction de traitement n'est pas automatiquement atomique avec offsets et state stores.

## Livrables

Topologie, tests, jeu de données déterministe, calcul oracle, configuration Streams, état local, sorties et analyse des événements tardifs.
