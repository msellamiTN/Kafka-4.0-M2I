# T02 — Architecture Apache Kafka

> **Question directrice :** quels composants coopèrent pour stocker et distribuer les événements ?

![Architecture Kafka](../assets/kafka-architecture.svg)

## Objectifs

Distinguer brokers, contrôleurs, producteurs, consommateurs et outils d'intégration ; expliquer le rôle du cluster ; situer les APIs Admin, Producer, Consumer, Streams et Connect ; comprendre plan de contrôle et plan de données.

## 1. Cluster et brokers

Un cluster Kafka est constitué d'un ou plusieurs serveurs appelés brokers. Un broker reçoit les écritures, stocke des partitions et sert les lectures. Un topic est réparti en partitions ; celles-ci peuvent être distribuées entre plusieurs brokers.

Les applications clientes ne s'exécutent pas dans les brokers. Producteurs et consommateurs sont des processus applicatifs externes qui communiquent via le protocole réseau Kafka.

## 2. Les clients et APIs

- Producer : publie des records dans des partitions.
- Consumer : lit des records et suit sa position.
- Admin : crée et inspecte les ressources Kafka.
- Kafka Streams : bibliothèque Java pour construire des traitements de flux.
- Kafka Connect : framework d'intégration entre Kafka et les systèmes externes.

Une application Kafka Streams agit à la fois comme consommateur des flux d'entrée et producteur des flux de sortie.

## 3. KRaft : gestion native des métadonnées

Kafka 4.0 utilise KRaft ; ZooKeeper n'est plus le mécanisme de coordination du cluster. KRaft s'appuie sur un quorum de contrôleurs et un journal de métadonnées répliqué pour gérer l'état du cluster.

- Broker : données des partitions, requêtes de lecture/écriture.
- Controller : métadonnées et coordination du cluster.

Un processus peut être configuré avec plusieurs rôles selon la topologie. En production, les contrôleurs sont généralement séparés des brokers pour l'isolation opérationnelle.

## 4. Plan de données et plan de contrôle

Le plan de données transporte et stocke les records : producteurs, brokers, partitions et consommateurs. Le plan de contrôle gère les métadonnées, configurations et changements de topologie.

Kafka Connect et Schema Registry sont des composants séparés du broker. Ils communiquent avec Kafka, mais ne sont pas le processus broker.

## 5. Chemin d'un événement

1. Le producteur obtient les métadonnées du topic.
2. Le partitionneur détermine la partition cible.
3. Le producteur envoie un batch au broker leader.
4. Le broker écrit le batch dans le journal.
5. Réplication et acknowledgements suivent la configuration.
6. Le consommateur récupère les records par polling.
7. Le groupe suit sa progression via les offsets committés.

Les garanties dépendent notamment de acks, réplication, ISR, idempotence, transactions et stratégie de commit.

## 6. Formation vs production

Le laboratoire de ce dépôt démarre un broker unique pour rendre les premiers concepts accessibles. Il ne démontre pas la tolérance à la perte d'un broker, la réplication entre brokers ni la haute disponibilité. Ces notions nécessitent un laboratoire multi-brokers KRaft distinct.

## À retenir

Broker et contrôleur ont des responsabilités différentes. Les clients sont externes au cluster. KRaft gère les métadonnées sans ZooKeeper. Connect et Schema Registry sont des services distincts. Le mono-broker est un environnement d'apprentissage.

## Auto-évaluation

1. Où s'exécute le code producteur ?
2. Quel est le rôle du contrôleur KRaft ?
3. Pourquoi Schema Registry n'est-il pas un broker ?
4. Qu'est-ce qui manque à un mono-broker pour démontrer la réplication ?

## Pour approfondir

- [Kafka 4.0 — Introduction](https://kafka.apache.org/40/documentation/#introduction)
- [Kafka 4.0 — KRaft](https://kafka.apache.org/40/documentation/#kraft)
- [Confluent — Platform overview](https://docs.confluent.io/platform/current/overview.html)

## Approfondissement — chemin de données et KRaft

![Quorum KRaft](../assets/diagrams/kraft-quorum.svg)

**Plan de contrôle :** quorum de contrôleurs KRaft et journal de métadonnées. **Plan de données :** producers, brokers, partitions, réplication et consumers. Un broker héberge des réplicas et sert les requêtes client ; les contrôleurs maintiennent les métadonnées et la coordination.

**Chemin d'écriture :** découverte métadonnées → partitionnement côté client → requête vers leader → append au journal → réplication selon la configuration → acknowledgement. **Chemin de lecture :** join group → affectation → fetch auprès des leaders → traitement → commit offset.

Documentez listeners, advertised.listeners, réseau, stockage, nombre de brokers/controllers, domaines de panne et supervision avant de déployer.

**Checkpoint :** retracez un record depuis l'appel producer jusqu'au broker leader sans confondre controller et broker.
