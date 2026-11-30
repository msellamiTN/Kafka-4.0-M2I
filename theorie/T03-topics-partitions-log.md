# T03 — Topics, partitions, journal et réplication

> **Question directrice :** comment Kafka combine-t-il ordre local, parallélisme, stockage durable et tolérance aux pannes ?

![Topic et partitions](../assets/topic-partitions.svg)

## 1. Topic et partition

Un topic est une catégorie logique d'événements. Il est divisé en une ou plusieurs partitions. Chaque partition est un journal ordonné append-only : les records sont ajoutés à la fin et identifiés par un offset propre à cette partition.

Un offset n'est pas un identifiant global du topic. Le couple topic-partition + offset localise un record.

## 2. Pourquoi partitionner ?

Le partitionnement permet de répartir les données sur plusieurs brokers, d'augmenter le parallélisme, de répartir le stockage et d'augmenter la capacité. En contrepartie, Kafka ne fournit pas d'ordre total entre toutes les partitions. L'ordre est garanti dans une partition.

## 3. Clés et partitionnement

La clé permet de router les événements liés vers une même partition avec le partitionneur standard. Utiliser order_id maintient les événements d'une commande dans la même partition ; utiliser customer_id favorise l'ordre par client.

La clé doit être choisie selon l'invariant métier. Une clé très fréquente peut créer une partition chaude. Ajouter des partitions peut modifier le routage futur des clés et ne réorganise pas les données déjà écrites.

## 4. Log, segments et rétention

Une partition est stockée sous forme de journal composé de segments. Les records sont ajoutés séquentiellement. Kafka conserve les données selon une durée ou une taille configurée.

- delete : les segments expirés selon les règles de rétention sont supprimés.
- compact : Kafka conserve au moins la dernière valeur connue pour une clé, selon les règles de compaction.

La compaction répond à un besoin de conservation d'état par clé ; elle ne remplace pas universellement la rétention temporelle.

## 5. Réplication : leader, followers et ISR

Chaque partition peut avoir plusieurs réplicas. Un réplica est désigné leader ; les autres suivent le journal du leader. Les producteurs et consommateurs communiquent normalement avec le leader pour cette partition.

L'ISR (in-sync replicas) représente les réplicas considérés synchronisés selon les règles Kafka. min.insync.replicas, combiné à acks=all, contrôle le niveau minimal d'accusés de réception requis pour accepter une écriture.

Un facteur de réplication 3 signifie trois copies de la partition, pas trois partitions distinctes.

## 6. KRaft et métadonnées

KRaft gère les métadonnées du cluster au moyen d'un quorum de contrôleurs. Il faut distinguer le journal des données des topics et le journal des métadonnées du cluster.

## À retenir

Ordre et offsets sont locaux à une partition. La clé détermine la localité métier. La réplication est au niveau partition. La rétention est indépendante de la consommation. Un mono-broker avec RF=1 ne démontre aucune redondance.

## Auto-évaluation

1. Pourquoi un topic à six partitions n'a-t-il pas un offset global unique ?
2. Quelle clé choisir pour garantir l'ordre par commande ?
3. Quelle différence entre delete et compact ?
4. Que signifie RF=3 ?
5. Quel est le rôle de min.insync.replicas avec acks=all ?

## Pour approfondir

- [Kafka 4.0 — Design](https://kafka.apache.org/40/documentation/#design)
- [Confluent — Kafka Design](https://docs.confluent.io/kafka/design/index.html)


## Illustration officielle Apache Kafka

La figure ci-dessous est publiée dans la documentation officielle Kafka 4.0. Elle montre deux producteurs qui écrivent dans les quatre partitions d'un topic. La couleur représente la clé : les événements d'une même clé sont dirigés vers la même partition.

![Figure officielle Apache Kafka : partitionnement d'un topic](https://kafka.apache.org/images/streams-and-tables-p1_p4.png)

<sub>Source et crédit : Apache Kafka Project, « Introduction », figure sur les partitions P1–P4. [Page source](https://kafka.apache.org/40/getting-started/introduction/) · [Fichier image officiel](https://kafka.apache.org/images/streams-and-tables-p1_p4.png). Image affichée depuis le site officiel, non modifiée.</sub>

**Lecture guidée de la figure :**
1. Un topic est divisé en partitions P1, P2, P3 et P4.
2. Les deux producteurs peuvent écrire dans différentes partitions, y compris dans une même partition.
3. Les événements de même clé sont envoyés à la même partition par le partitionneur utilisé.
4. L'ordre est garanti à l'intérieur de chaque partition, mais la figure ne représente pas un ordre total entre P1 et P4.
5. Le choix de clé détermine donc l'unité métier pour laquelle on veut préserver l'ordre.

## Approfondissement — réplication et ISR

![Réplication](../assets/diagrams/replication-isr.svg)

Chaque partition possède un leader et des followers. ISR désigne les réplicas considérés synchronisés selon les règles Kafka. Avec acks=all, min.insync.replicas fixe le nombre minimal de réplicas synchronisés requis pour accepter l'écriture. Cette protection peut rendre les écritures indisponibles si le nombre de réplicas disponibles devient insuffisant.

**Retention delete** retire des segments éligibles selon temps/taille. **Compaction** conserve les dernières valeurs par clé selon les règles de compactage et tombstones ; ce n'est pas un historique d'audit complet.

**Exercice :** pour 12 partitions et RF=3 sur trois brokers, dessinez les réplicas puis simulez la perte d'un broker. Expliquez pourquoi un cluster mono-broker ne permet pas de tester ce scénario.
