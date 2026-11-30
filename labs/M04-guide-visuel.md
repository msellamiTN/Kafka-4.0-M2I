# M04 — Consommateurs, groupes et offsets

> Mission Retail : traiter les commandes sans perdre la maîtrise de la progression.

![Cycle consumer](../assets/diagrams/delivery-semantics.svg)

## Objectifs
Expliquer partition assignment, consumer group, rebalance, offset courant/committé ; choisir une stratégie de commit ; diagnostiquer lag et doublons ; concevoir un traitement idempotent.

## 1. Préparer
```bash
docker compose up -d
docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --create --if-not-exists --topic retail.orders --partitions 3 --replication-factor 1
export KAFKA_BOOTSTRAP_SERVERS=localhost:9092
python src/producers/orders_producer.py
python src/consumers/orders_consumer.py
```
Le consommateur utilise un `group.id` stable, `auto.offset.reset=earliest` et `enable.auto.commit=False`. Il traite avant commit synchrone.

## 2. Observer le groupe
```bash
docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --list
docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --describe --group retail-orders-analytics-v1
```
Lancez deux instances avec le même group id, observez l'affectation, puis changez le group id de la seconde : les groupes lisent indépendamment le topic. Un groupe ne peut pas attribuer une partition à deux membres actifs simultanément. Si consommateurs > partitions, certains membres restent inactifs.

**Attention :** `auto.offset.reset` ne s'applique qu'en l'absence d'offset committé valide ou si l'offset n'est plus disponible ; ce n'est pas « toujours relire depuis le début ».

## 3. Rebalance
L'arrivée/le départ d'un membre, un timeout ou un changement d'abonnement peut déclencher une réaffectation. Un traitement long qui n'appelle pas `poll` assez souvent peut dépasser `max.poll.interval.ms`.

## 4. Commit et doublons
Crash après effet métier mais avant commit : message potentiellement relu. Crash après commit mais avant effet métier : traitement potentiellement perdu. Le commit Kafka et une écriture SQL/HTTP externe ne sont pas automatiquement atomiques.

## 5. Atelier panne
Ajoutez un délai avant commit, traitez un message, interrompez le processus pendant le délai, redémarrez le même groupe et identifiez le rejeu. Rendez l'effet métier idempotent via `event_id`, contrainte d'unicité, upsert ou opération conditionnelle.

## 6. Défi
Pour un consommateur de paiements : identifiez les fenêtres de crash, doublons, clé d'idempotence et stratégie de commit.

## Dépannage
| Symptôme | Cause à vérifier |
|---|---|
| Aucun message | bootstrap/topic/groupe, offsets déjà en fin |
| Relecture | offset absent, reset policy, commit tardif |
| Lag croissant | débit entrée > traitement, erreurs, pauses |
| Rebalances répétés | membres instables, polling lent |
| Partition inactive | moins de partitions que membres |

## Preuves
Sortie describe group, comparaison deux groupes/deux membres, scénario crash, proposition d'idempotence et limites.
