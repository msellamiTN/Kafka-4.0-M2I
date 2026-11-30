# Glossaire Apache Kafka 4.0

| Terme | Définition |
|---|---|
| Broker | Serveur Kafka qui héberge des réplicas et traite les requêtes client. |
| Controller | Rôle KRaft participant au quorum et à la gestion des métadonnées. |
| Event | Fait métier/technique représenté par key, value, timestamp et headers éventuels. |
| ISR | In-Sync Replicas : réplicas considérés synchronisés. |
| KRaft | Gestion des métadonnées Kafka via un quorum Raft. |
| Leader | Réplica qui reçoit normalement les écritures d'une partition. |
| Offset | Position d'un record dans une partition donnée. |
| Partition | Journal ordonné, unité de parallélisme et de réplication d'un topic. |
| Producer | Client qui publie des records. |
| Consumer group | Membres qui se répartissent les partitions d'un topic. |
| Retention | Politique de conservation selon durée ou taille. |
| Compaction | Conservation des dernières valeurs par clé selon les règles Kafka. |
| Tombstone | Record à valeur null, utilisé notamment pour signaler une suppression dans un topic compacté. |
| Schema Registry | Service de gestion de schémas et règles de compatibilité pour les clients intégrés. |
| Source connector | Connecteur qui importe les données d'un système externe vers Kafka. |
| Sink connector | Connecteur qui exporte les données Kafka vers un système externe. |
| KStream | Abstraction Kafka Streams représentant un flux d'événements. |
| KTable | Abstraction Kafka Streams représentant un état évolutif par clé. |
| Changelog topic | Topic journalisant les changements d'un état, notamment pour restaurer un state store. |

## Distinctions essentielles
- Topic ≠ partition : catégorie logique vs journal ordonné.
- Offset ≠ identifiant global : offset local à une partition.
- Replication factor ≠ nombre de partitions : copies par partition.
- Connect ≠ Streams : intégration source/sink vs traitement applicatif.
- Exactly-once Kafka ≠ effet externe automatiquement unique.
