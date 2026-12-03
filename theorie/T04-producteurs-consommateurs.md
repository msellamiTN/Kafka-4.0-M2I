# T04 — Producteurs, consommateurs et garanties de livraison

> **Question directrice :** que signifie réellement « un message est livré » et comment maîtriser doublons et pertes ?

## 1. Le producteur Java

Le producteur sérialise clé et valeur, sélectionne une partition, regroupe les records en batches et les transmet au broker leader. Le client Java natif utilise `KafkaProducer<K,V>` et `ProducerRecord<K,V>`.

- acks=0 : le producteur n'attend pas l'accusé de réception du broker.
- acks=1 : le leader accuse réception après l'écriture locale.
- acks=all : le leader attend les réplicas requis par la configuration ISR.
- enable.idempotence=true : limite les doublons causés par les retries du producteur dans les conditions prises en charge.
- linger.ms, batch.size et compression influencent batching, débit et latence.

L'accusé de réception ne garantit pas que l'effet métier a été appliqué dans une base externe.

## 2. Le consommateur Java

Le consommateur natif utilise `KafkaConsumer<K,V>` et le modèle pull : il demande des records au broker. Il conserve une position de lecture et peut avancer indépendamment des autres groupes.

L'offset courant en mémoire et l'offset committé sont distincts. Le commit enregistre la progression que le groupe pourra reprendre après redémarrage.

## 3. Consumer groups

Les consommateurs qui partagent le même `group.id` se répartissent les partitions d'un topic. Dans le modèle classique, une partition est affectée à un seul membre du groupe à un instant donné. Si le nombre de consommateurs dépasse celui des partitions, certains restent inactifs pour ce topic.

Deux groupes différents peuvent relire les mêmes événements indépendamment. Un changement d'appartenance ou d'affectation peut déclencher un rebalance.

## 4. Sémantiques de traitement

- At-most-once : un record peut être perdu, mais n'est pas retraité après un commit trop tôt.
- At-least-once : le record est retraité en cas d'incertitude ; des doublons sont possibles.
- Exactly-once : Kafka offre des mécanismes transactionnels et idempotents pour certains flux Kafka-to-Kafka. Une garantie de bout en bout vers un système externe exige que ce système participe à une stratégie transactionnelle ou idempotente adaptée.

Commit avant traitement : risque de perte. Commit après traitement : risque de doublon si l'application tombe après l'effet métier mais avant le commit.

## 5. Idempotence métier

Un traitement idempotent peut être rejoué sans appliquer plusieurs fois le même effet. Exemple : conserver `event_id` dans une table avec contrainte d'unicité, ou faire un upsert déterministe sur un identifiant métier.

## 6. Scénario de panne

1. Le consumer lit OrderCreated.
2. Il enregistre la commande dans une base.
3. Le processus tombe avant le commit Kafka.
4. À la reprise, Kafka renvoie le même événement.
5. Le stockage doit reconnaître l'événement déjà appliqué.

## À retenir

Le Producer idempotent et le traitement métier idempotent ne sont pas synonymes. Les offsets committés représentent la progression récupérable. At-least-once implique de concevoir contre les doublons. Exactly-once doit être qualifié par le périmètre réel de la transaction.

## Auto-évaluation

1. Pourquoi acks=all ne garantit-il pas une transaction métier externe ?
2. Que se passe-t-il si un groupe a deux partitions et cinq consommateurs ?
3. Pourquoi commit après traitement peut-il produire un doublon ?
4. Comment rendre une écriture en base idempotente ?

## Pour approfondir

- [Kafka 4.0 — Producer configs](https://kafka.apache.org/40/configuration/producer-configs/)
- [Kafka 4.0 — Consumer configs](https://kafka.apache.org/40/configuration/consumer-configs/)
- [Kafka 4.0 — Java API](https://kafka.apache.org/40/javadoc/)
