# M04 — Consumer Java natif : groupes, offsets et reprise

**Durée cible : 3 h 30** · **API :** Apache Kafka Java Client 4.0.0

> Mission Retail : lire les commandes avec un groupe de traitement, maîtriser l'offset de reprise et éviter les pertes silencieuses en cas d'échec métier.

## Résultats attendus

Vous saurez :
- utiliser `KafkaConsumer`, `subscribe`, `poll` et fermer proprement le consumer ;
- expliquer assignation, groupes, rebalances et `max.poll.interval.ms` ;
- différencier position locale, offset committé et lag ;
- mettre en œuvre un commit manuel après traitement réussi ;
- démontrer un rejeu après crash avant commit ;
- proposer une stratégie d'idempotence pour un effet métier externe.

**Acceptation :** deux membres partagent les partitions, deux groupes lisent indépendamment, un scénario de rejeu est observé, et le plan de gestion d'erreur est documenté.

## 1. Préparer les données

Démarrer Kafka et créer le topic `retail.orders` avec trois partitions (RF=1 sur Compose simple). Produire quelques événements depuis M03.

## 2. Configuration Consumer

```java
Properties props = new Properties();
props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
props.put(ConsumerConfig.GROUP_ID_CONFIG, "retail-orders-processor-v1");
props.put(ConsumerConfig.CLIENT_ID_CONFIG, "orders-consumer-1");
props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 100);
```

`auto.offset.reset` intervient seulement si aucun offset committé valide n'existe ou si l'offset n'est plus disponible. `earliest` ne force pas à relire un groupe qui a déjà une position committée valide.

## 3. Boucle poll / traitement / commit

```java
try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {
    consumer.subscribe(List.of("retail.orders"));
    while (running) {
        ConsumerRecords<String, String> records =
            consumer.poll(Duration.ofMillis(500));
        for (ConsumerRecord<String, String> record : records) {
            validateAndProcess(record.value()); // exception = pas de commit de ce lot
        }
        if (!records.isEmpty()) {
            consumer.commitSync();
        }
    }
}
```

Cet extrait est une base didactique ; le traitement par lot exige un choix réfléchi si un enregistrement échoue au milieu du lot. Ne pas committer après un échec partiel. Pour une démonstration par message, committer explicitement l'offset suivant de la partition uniquement après le succès du message. Une application réelle doit concevoir retry borné, pause/resume et DLQ/quarantaine.

## 4. Deux membres, même groupe

Lancer deux instances avec le même `group.id`, mais des `client.id` distincts. Vérifier :
```bash
docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh \
  --bootstrap-server kafka:29092 --describe --group retail-orders-processor-v1
```

Avec trois partitions et deux membres, les partitions sont partagées entre ces membres. Le détail de l'affectation dépend de l'assignor et du protocole. Un quatrième membre peut rester sans partition si le topic possède seulement trois partitions.

## 5. Deux groupes, deux lectures indépendantes

Créer un deuxième `group.id`. Ce groupe possède ses propres offsets et peut relire le même topic indépendamment du premier groupe.

## 6. Position, committed offset et lag

- Position : prochain offset que l'instance consommera, état local.
- Committed offset : position de reprise enregistrée par le groupe dans Kafka.
- Lag : différence de positions ; interpréter par partition et dans le temps, pas uniquement par un chiffre total.

## 7. Rebalance et polling

Un membre doit continuer à appeler `poll()`. Un traitement bloquant qui dépasse `max.poll.interval.ms` peut entraîner la perte de l'appartenance au groupe et le déplacement des partitions. Le réglage du timeout ne remplace pas le diagnostic de la durée de traitement.

Utiliser `ConsumerRebalanceListener` pour observer révocation/assignation et effectuer les sauvegardes/commits nécessaires avant la perte d'une partition.

## 8. Atelier de rejeu

1. Produire un événement frais et utiliser un nouveau groupe.
2. Traiter l'événement mais interrompre le processus avant le commit.
3. Redémarrer le même groupe.
4. Observer la relecture de l'événement.
5. Comparer l'effet métier et l'offset.

Ne pas promettre un doublon à chaque interruption : il dépend du moment exact et de l'état du commit.

## 9. Sémantique de livraison

| Ordre | Risque |
|---|---|
| Commit puis traitement | Perte possible de l'effet métier après crash |
| Traitement puis commit | Doublon possible après crash entre effet et commit |
| Traitement Kafka transactionnel | Peut lier sorties Kafka et offsets dans une transaction Kafka |

Pour un système externe, choisir une stratégie dédiée : clé idempotente, contrainte unique, inbox/outbox, upsert ou transaction coordonnée lorsque le système le permet. Le commit Kafka seul ne rend pas l'effet SQL atomique.

## 10. Défi autonome

Écrire un consumer qui traite une commande et met à jour un registre métier simulé. Provoquer une panne entre traitement et commit. Proposer et tester une stratégie de déduplication basée sur `event_id`.

## Livrables

- Code Java et POM.
- Log de l'assignation de partitions.
- Sortie de `kafka-consumer-groups --describe`.
- Preuve du rejeu.
- Analyse de stratégie commit/retry/DLQ.
