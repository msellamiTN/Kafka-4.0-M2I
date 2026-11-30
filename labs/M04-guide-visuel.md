# M04 — Consommateurs Kafka, groupes et offsets

**Durée : 3 h 30** · **Client :** confluent-kafka-python

> Mission Retail : consommer les commandes sans perdre la maîtrise de la progression, comprendre la répartition des partitions et rendre les effets métier résistants aux rejeux.

![Cycle consumer](../assets/diagrams/delivery-semantics.svg)

## Objectifs et critères de réussite

Vous devez savoir :
- expliquer topic, partition, consumer group, membre, assignment, offset et lag ;
- lancer plusieurs membres dans un même groupe et comparer deux groupes ;
- expliquer les rebalances et le rôle de `max.poll.interval.ms` ;
- choisir quand committer un offset ;
- démontrer le rejeu après interruption avant commit ;
- distinguer livraison Kafka et effet métier idempotent.

**Acceptation :** vous produisez les preuves d'affectation, expliquez l'état des offsets, provoquez un rejeu contrôlé et proposez une stratégie de déduplication métier.

## 1. Préparer le topic et produire des événements

Depuis la racine du dépôt :

~~~bash
docker compose up -d
docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --create --if-not-exists --topic retail.orders --partitions 3 --replication-factor 1
python src/producers/orders_producer.py --count 30
~~~

Le broker de base est mono-nœud, RF=1. Cela n'empêche pas d'étudier les groupes, offsets et rebalances, mais ne prouve pas la haute disponibilité.

Bootstrap :
- Python sur l'hôte : `localhost:9092`
- Python dans le réseau Compose : `kafka:29092`

## 2. Lire le consommateur

Fichier : `src/consumers/orders_consumer.py`.

Configuration importante :

~~~python
{
    "group.id": "retail-orders-analytics-v1",
    "auto.offset.reset": "earliest",
    "enable.auto.commit": False,
    "enable.auto.offset.store": False,
}
~~~

- `group.id` identifie le groupe et donc l'espace de progression committée.
- Les membres du même groupe se partagent les partitions.
- Deux groupes différents consomment indépendamment le même topic.
- `auto.offset.reset` s'applique seulement lorsqu'aucun offset committé valide n'existe ou qu'il n'est plus disponible.
- Le commit est désactivé automatiquement : le code commit explicitement après le traitement réussi.
- `enable.auto.offset.store=false` rend explicite le contrôle de l'offset stocké par le client.

Le commit d'un message enregistre la position suivante à reprendre, c'est-à-dire après l'offset traité.

## 3. Exécuter un consommateur

~~~bash
python src/consumers/orders_consumer.py --max-messages 10
~~~

Le script affiche les événements traités et un résumé JSON. Pour poursuivre en boucle continue, omettre `--max-messages` ou utiliser `--max-messages 0`.

Vérifier l'état du groupe :

~~~bash
docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --list
docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --describe --group retail-orders-analytics-v1
~~~

Observer pour chaque partition : CURRENT-OFFSET, LOG-END-OFFSET, LAG et CONSUMER-ID. Le lag est une différence de positions, pas nécessairement un nombre exact d'événements métier non traités si des transactions ou des trous d'offset interviennent.

## 4. Comprendre l'affectation des partitions

Dans trois terminaux, lancer deux membres du même groupe :

~~~bash
python src/consumers/orders_consumer.py --group-id retail-lab-A --client-id member-A
python src/consumers/orders_consumer.py --group-id retail-lab-A --client-id member-B
~~~

Puis observer :

~~~bash
docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --describe --group retail-lab-A
~~~

Avec trois partitions et deux membres, les partitions sont réparties entre les deux membres selon l'assignor et l'état du groupe. Une partition donnée n'est attribuée qu'à un seul membre actif du groupe à un instant donné. Le partage précis peut varier.

Créer un deuxième groupe :

~~~bash
python src/consumers/orders_consumer.py --group-id retail-lab-B --client-id member-C --max-messages 10
~~~

Le groupe B dispose de sa propre progression et peut relire les mêmes enregistrements indépendamment du groupe A.

**Prédiction :** que se passe-t-il avec quatre membres dans le groupe A pour seulement trois partitions ? Au moins un membre ne recevra aucune partition.

Arrêter proprement un membre avec Ctrl+C et relancer la commande `--describe`. L'arrivée ou le départ d'un membre peut provoquer un rebalance.

## 5. Rebalance et polling

Un rebalance redistribue les partitions entre les membres du groupe. Il peut être déclenché par l'arrivée ou le départ d'un membre, une modification d'abonnement, ou une expiration de session.

Le consommateur doit continuer à appeler `poll`. Un traitement bloquant trop long sans polling peut dépasser `max.poll.interval.ms`, provoquer la perte de l'appartenance au groupe et une réaffectation.

Le script expose `--max-poll-interval-ms` et refuse une pause de démonstration supérieure à ce seuil. En production, ne résolvez pas un traitement lent uniquement en augmentant les timeouts : mesurez le temps de traitement, découpez le travail, utilisez pause/resume avec prudence ou déléguez à une architecture de traitement maîtrisée.

## 6. Commit : après traitement, jamais par réflexe

Le script utilise `commit(message=msg, asynchronous=False)` après le traitement. Le commit synchrone simplifie la démonstration mais peut réduire le débit ; il ne rend pas atomique une écriture externe.

Deux fenêtres de panne :

| Ordre | Fenêtre de panne | Conséquence possible |
|---|---|---|
| Effet métier puis commit | Crash après effet, avant commit | Le message est relu : doublon possible |
| Commit puis effet métier | Crash après commit, avant effet | L'effet métier peut être perdu |

Pour un traitement qui écrit dans une base de données, l'application doit gérer la déduplication/atomicité côté système métier. Exemples : contrainte unique sur `event_id`, upsert idempotent, table inbox, transaction outbox/inbox ou transaction coordonnée lorsque réellement supportée.

## 7. Atelier — provoquer un rejeu contrôlé

1. Produire quelques événements frais :

~~~bash
python src/producers/orders_producer.py --count 5
~~~

2. Lancer le consommateur sur un nouveau groupe, avec une pause avant commit :

~~~bash
python src/consumers/orders_consumer.py --group-id retail-replay-lab --max-messages 1 --pause-before-commit 20
~~~

3. Dès que `PAUSE_AVANT_COMMIT` apparaît, interrompre avec Ctrl+C avant la fin des 20 secondes.
4. Relancer le même groupe :

~~~bash
python src/consumers/orders_consumer.py --group-id retail-replay-lab --max-messages 1
~~~

5. Comparer les `event_id` et les offsets. Le message dont le traitement a commencé mais dont l'offset n'a pas été committé peut être relu.

Ne pas confondre la démonstration d'un rejeu avec une garantie de doublon à chaque interruption : l'instant exact de l'arrêt et l'état du commit comptent.

## 8. Atelier — comparer commit explicite et absence de commit

~~~bash
python src/consumers/orders_consumer.py --group-id retail-no-commit --max-messages 3 --commit-mode manual
python src/consumers/orders_consumer.py --group-id retail-no-commit --max-messages 3 --commit-mode manual
~~~

Le mode manual ne commit aucun offset. Le même groupe peut donc relire les mêmes messages au redémarrage. Ce mode est une expérience, pas une recommandation de production.

## 9. Lag et diagnostic

| Symptôme | Vérifications |
|---|---|
| Aucun message | Bootstrap, topic, groupe, offset committé, reset policy |
| Relecture au redémarrage | Offset non committé, commit tardif, groupe différent |
| Lag qui augmente | Débit entrant supérieur au débit de traitement, erreurs, partitions déséquilibrées |
| Rebalances répétés | Membres instables, timeout session, polling trop lent |
| Membre sans partition | Nombre de membres supérieur au nombre de partitions |
| Messages bloqués | Poison pill, exception de traitement, stratégie retry/DLQ absente |

Commandes utiles :

~~~bash
docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --describe --group retail-replay-lab
docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --state --group retail-replay-lab
docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --members --verbose --group retail-replay-lab
~~~

Les options exactes disponibles peuvent varier selon la distribution et la version du script ; utilisez `--help` si une option n'est pas reconnue.

## 10. Défi : consommateur de paiements

Proposez une architecture pour traiter des paiements :
- Quelle clé d'événement sert à la déduplication ?
- Quand l'offset est-il committé ?
- Comment éviter le double débit après crash ?
- Que faire d'un événement invalide ou impossible à traiter ?
- Comment éviter qu'un poison pill bloque indéfiniment une partition ?
- Quelles métriques suivre : lag, durée de traitement, erreurs, retries, rebalances ?

Votre proposition doit identifier les garanties et les limites, pas seulement citer « exactly once ».

## 11. Nettoyage et preuves

Les groupes sont conservés dans les métadonnées Kafka. Ne supprimez pas le topic partagé `retail.orders` avant d'avoir terminé les modules qui en dépendent.

Preuves attendues :
- sortie `--describe` pour un groupe de deux membres ;
- comparaison de deux groupes indépendants ;
- observation d'un rebalance ;
- événement rejoué et explication de la fenêtre de panne ;
- proposition de déduplication métier ;
- auto-évaluation dans le journal apprenant.

**Statut :** tests unitaires et compilation syntaxique vérifient le code local. Les rebalances, commits et rejeux doivent être observés avec un broker actif ; ils ne sont pas simulés par les tests unitaires.
