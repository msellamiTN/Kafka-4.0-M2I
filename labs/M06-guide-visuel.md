# M06 — Kafka Streams en Java : topologies, état et fenêtres

**Durée cible : 4 h** · **Dépendance :** `org.apache.kafka:kafka-streams:4.0.0`

## Objectifs

Construire une topologie Java, distinguer KStream/KTable, opérations stateless/stateful, event time/processing time, fenêtres, grace period, repartitionnement, state stores et garanties.

## Environnement

JDK 21, Maven, broker Kafka 4.0.0. Créer le topic `retail.orders` et produire des événements conformes au catalogue. Le topic de sortie du lab est `retail.customer-sales-5m`.

## Architecture logique

```mermaid
flowchart LR
 I[retail.orders] --> S[Source KStream]
 S --> V[Validation JSON]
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

Lire `OrderCreated`, convertir le montant `amount_minor` en centimes, agréger par client dans des fenêtres tumbling de cinq minutes et publier les mises à jour dans le topic de sortie. La clé d'origine peut être `order_id` ; l'agrégation par `customer_id` impose un changement de clé et donc un repartitionnement.

## Implémentation Java

Le code exécutable se trouve sous `streams-java/`. Il utilise Jackson pour lire le JSON, `event_time` comme timestamp d'événement et un montant entier en unités mineures. Ce choix rend le calcul monétaire déterministe ; le format doit rester identique au catalogue métier.

## TopologyTestDriver

La suite JUnit doit :
1. injecter plusieurs commandes d'un même client ;
2. vérifier la somme en centimes ;
3. injecter deux clients différents ;
4. vérifier les fenêtres distinctes ;
5. tester un événement tardif avant/après grace period ;
6. tester un payload invalide.

Comparer les sorties à un oracle Java indépendant, pas à la même fonction de calcul que la topologie.

## Exécution et tests

```bash
cd streams-java
mvn test
mvn exec:java -Dexec.mainClass=com.data2ai.academy.OrdersAggregation
```

## Exactly-once

Kafka Streams propose une garantie exactly-once configurable pour les opérations Kafka intégrées à son modèle transactionnel. Une requête HTTP ou une écriture SQL exécutée dans une fonction de traitement n'est pas automatiquement atomique avec offsets et state stores.

## Livrables

Topologie, tests, jeu de données déterministe, calcul oracle, configuration Streams, état local, sorties et analyse des événements tardifs.
