# T06 — Intégration et traitement : Kafka Connect et Kafka Streams

## 1. Kafka Connect : déplacer les données

Kafka Connect est un framework pour intégrer Kafka avec des systèmes externes. Un connecteur source lit un système externe et publie dans Kafka. Un connecteur sink lit des topics et écrit vers un système cible.

- Worker : processus qui exécute les connecteurs.
- Connector : configuration logique d'intégration.
- Task : unité d'exécution parallèle.
- Config/offset/status topics : stockage interne de l'état Connect en mode distribué.

Connect n'est pas un moteur général de transformation métier. Les traitements riches doivent être confiés à un moteur adapté.

## 2. Kafka Streams : calculer sur les flux

Kafka Streams est une bibliothèque Java pour construire des applications de traitement de flux. Elle fournit KStream et KTable, transformations, agrégations, jointures, fenêtres, state stores et mécanismes de tolérance aux pannes intégrés à Kafka.

Une application définit une topologie : un graphe de processeurs et de flux. Les partitions des topics alimentent les tâches de traitement et permettent le parallélisme.

## 3. KStream et KTable

- KStream : séquence d'événements, chaque record étant un fait.
- KTable : représentation évolutive d'un état par clé, mise à jour par les événements reçus.

Les commandes forment un flux ; le total cumulé des ventes par client peut être représenté comme une table agrégée.

## 4. Temps et fenêtres

Les événements ont des timestamps. Les traitements temporels peuvent utiliser le temps d'événement, le temps de traitement ou le temps d'ingestion selon le besoin. Les fenêtres regroupent les événements par période ; les retards et désordres d'arrivée exigent une politique de grace et de gestion de l'avancement temporel.

## 5. Ne pas confondre Kafka Streams et Python

Kafka Streams est une bibliothèque Java officielle. Un pipeline Python construit avec confluent-kafka peut consommer, transformer et republier des événements, mais ce n'est pas Kafka Streams. Le cours distingue le TP Kafka Streams en Java et l'extension Python consume-transform-produce.

## 6. Architecture intégrée

Source DB/API → Kafka Connect Source → topic brut → Kafka Streams → topic enrichi → Kafka Connect Sink → entrepôt, index ou stockage.

Schema Registry peut gouverner les schémas partagés par les clients configurés pour utiliser les sérialiseurs compatibles.

## À retenir

Connect est un framework d'intégration source/sink. Streams est une bibliothèque de traitement Java. KStream modélise les événements ; KTable modélise l'état par clé. Le parallélisme Streams est lié aux partitions.

## Auto-évaluation

1. Différence entre source connector et sink connector ?
2. Quel rôle jouent les tasks ?
3. Différence conceptuelle entre KStream et KTable ?
4. Pourquoi un programme Python consume-transform-produce n'est-il pas Kafka Streams ?

## Pour approfondir

- [Kafka 4.0 — Kafka Streams](https://kafka.apache.org/40/documentation/streams/)
- [Kafka 4.0 — Kafka Connect](https://kafka.apache.org/40/documentation/#connect)
- [Confluent — Kafka Streams concepts](https://docs.confluent.io/platform/current/streams/concepts.html)
- [Confluent — Kafka Connect](https://docs.confluent.io/platform/current/connect/index.html)

## Approfondissement — Connect vs Streams

![Kafka Connect](../assets/diagrams/connect-architecture.svg)

Connect : Source importe vers Kafka ; Sink exporte depuis Kafka. Les workers hébergent les connecteurs et les tasks exécutent le transfert. Inspectez l'état connector/task, logs, converters, credentials et système cible en cas d'échec.

![Kafka Streams](../assets/diagrams/streams-topology.svg)

Streams est une bibliothèque Java. Une topology assemble sources, processeurs et sinks ; KStream modélise un flux d'événements, KTable un état évolutif par clé. Les opérations stateful s'appuient sur state stores et changelog topics. Distinguez event-time, processing-time, fenêtres et événements tardifs.

Le pipeline Python consume-transform-produce du cours est un exercice client, pas Kafka Streams.
