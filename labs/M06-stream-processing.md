# M06 — Traitement de flux et Kafka Streams

**Durée :** 4 h — **Mission :** calculer des indicateurs en temps réel sur les commandes.

## Notions
Transformations stateless, agrégations stateful, event time, processing time, fenêtres, jointures, state stores, changelog topics et sémantique exactly-once.

## Deux parcours distincts
1. **Apache Kafka Streams :** développement Java avec l'API officielle, KStream/KTable, fenêtre, agrégation, store et topologie.
2. **Parcours Python :** consume-transform-produce avec `confluent-kafka`. Il s'agit d'une application Python de traitement de flux, pas de la bibliothèque Kafka Streams.

## Défi
Calculer le total des commandes par client sur des fenêtres tumbling de cinq minutes. Expliquer les limites liées aux événements retardés et désordonnés.
