# M03 — Producer Java natif : produire de façon fiable

**Durée cible : 3 h 30** · **API :** Apache Kafka Java Client 4.0.0 · **Niveau :** débutant/intermédiaire Kafka

> Mission Retail : publier des événements de commande traçables, choisir une clé métier, comprendre les garanties de livraison et mesurer le débit.

## Résultats attendus

Vous saurez :
- utiliser `KafkaProducer<K,V>` et `ProducerRecord<K,V>` ;
- expliquer la sérialisation, la partition, le buffer, le thread Sender et les callbacks ;
- choisir une clé d'après un invariant d'ordre ;
- justifier `acks`, l'idempotence, les retries, `delivery.timeout.ms` ;
- traiter les erreurs et fermer proprement le producteur ;
- produire une mesure reproductible (débit, latence si collectée, payload, configuration, environnement).

**Acceptation :** le producteur compile, les tests unitaires passent, le broker confirme les enregistrements, la distribution des partitions est observée et un rapport de performance reproductible est remis.

## 1. Préparer le projet

Prérequis : JDK 21, Maven, Docker Compose. Vérifier :
```bash
java -version
mvn -version
docker compose ps
```

Le broker de base écoute sur `localhost:9092` depuis l'hôte. Créer le topic :
```bash
docker exec kafka /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka:29092 --create --if-not-exists \
  --topic retail.orders --partitions 3 --replication-factor 1
```

**Important :** RF=1 est suffisant pour apprendre Producer API, mais ne teste pas la durabilité multi-réplicas. Les tests ISR se font dans M02.

## 2. Prédire avant de coder

Dans le journal, répondre :
1. Deux commandes qui ont la même clé iront-elles vers la même partition ?
2. Deux clés distinctes iront-elles forcément dans des partitions distinctes ?
3. `acks=all` sur RF=1 signifie-t-il trois copies ?
4. Le callback de livraison prouve-t-il que le consommateur a traité la commande ?
5. L'idempotence empêche-t-elle deux POST métier identiques de créer deux événements ?

## 3. Lire le modèle d'exécution

```mermaid
flowchart LR
 A[Application Java] --> B[Serializer]
 B --> C[Partitioner]
 C --> D[RecordAccumulator]
 D --> E[Sender thread]
 E --> F[Leader Kafka]
 F --> E
 E --> G[Callback / Future]
```

`send()` est asynchrone : le client sérialise, choisit une partition et place l'enregistrement dans un accumulateur. Le thread Sender transmet les batches. Le callback informe du résultat de livraison selon les paramètres. Il ne représente pas un accusé du traitement métier en aval.

## 4. Implémenter l'événement

Le modèle métier utilise `amount_minor` (centimes EUR) pour éviter les ambiguïtés d'arrondi monétaire. Chaque événement possède un `event_id` stable pour cette occurrence.

Exemple de payload JSON :
```json
{
  "event_id": "f6d1d2e1-...",
  "event_type": "OrderCreated",
  "order_id": "ORD-1001",
  "customer_id": "CUST-0042",
  "amount_minor": 8990,
  "currency": "EUR",
  "event_time": "2026-12-03T09:15:00Z",
  "schema_version": 1
}
```

Dans ce premier lab, Jackson encode l'objet en JSON. Avro et le registre seront étudiés en M05.

## 5. Configuration minimale

Extrait de configuration du producteur :
```java
Properties props = new Properties();
props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
props.put(ProducerConfig.CLIENT_ID_CONFIG, "retail-orders-producer");
props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
props.put(ProducerConfig.ACKS_CONFIG, "all");
props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
props.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "lz4");
props.put(ProducerConfig.LINGER_MS_CONFIG, 10);
props.put(ProducerConfig.BATCH_SIZE_CONFIG, 32_768);
```

La version 4.0 du client et ses valeurs par défaut doivent être vérifiées dans la documentation/API de la version utilisée ; le lab fixe explicitement les paramètres qui font partie de l'expérience. `acks=all` n'assure pas trois copies si le topic est RF=1.

## 6. Envoyer avec clé et callback

Extrait central :
```java
ProducerRecord<String, String> record =
    new ProducerRecord<>("retail.orders", orderId, json);
producer.send(record, (metadata, exception) -> {
    if (exception != null) {
        deliveryFailures.increment();
        logger.error("Delivery failed for orderId={}", orderId, exception);
        return;
    }
    delivered.increment();
    logger.info("Delivered topic={} partition={} offset={}",
        metadata.topic(), metadata.partition(), metadata.offset());
});
```

Le callback ne doit pas effectuer de traitements lourds. Les exceptions de livraison doivent être comptabilisées et traitées selon la stratégie de l'application ; ne pas les ignorer.

À la fin, appeler `flush()` ou `close()` avec une durée de fermeture maîtrisée. La fermeture doit attendre les enregistrements en attente dans les limites configurées.

## 7. Expériences

### A. Routage par clé
Produire 100 événements avec `order_id` comme clé ; puis recommencer avec `customer_id`. Comparer la distribution et expliquer l'invariant d'ordre recherché.

### B. Batching
Comparer `linger.ms=0` et `linger.ms=10`, puis ajouter LZ4. Garder constant le volume, taille du payload et environnement. Faire au moins trois répétitions et noter la médiane.

### C. Erreurs
Arrêter Kafka avant l'envoi, puis le redémarrer. Relever l'erreur et le comportement des callbacks. Distinguer erreur de connexion, timeout de livraison, erreur de sérialisation et refus broker.

## 8. Vérifier côté Kafka

```bash
docker exec kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server kafka:29092 --topic retail.orders \
  --from-beginning --property print.key=true
```

Comparer le nombre produit au nombre livré et au nombre consommé. Ces compteurs peuvent différer en cas d'erreur, d'arrêt anticipé ou de messages antérieurs.

## 9. Défi autonome

Implémenter un mode `--key-mode order|customer`, ajouter un compteur par partition dans le callback, et produire un rapport comparatif. Proposer une stratégie métier pour éviter qu'un retry HTTP crée une commande double (clé d'idempotence métier ou contrainte transactionnelle), sans confondre cette stratégie avec l'idempotence Kafka du producer.

## 10. Livrables et preuves

- Code Java, POM et configuration.
- Sortie des tests unitaires.
- Extrait de messages Kafka avec clés/partition/offset.
- Rapport de benchmark (matériel, versions, nombre, payload, acks, compression, linger, répétitions).
- Note de décision sur la clé et la sémantique de livraison.

## Auto-évaluation

1. Que signifie un callback réussi ?
2. Pourquoi `acks=all` ne signifie-t-il pas RF=3 ?
3. Quelle est la différence entre `order_id` et `event_id` ?
4. Pourquoi augmenter le nombre de partitions peut-il changer le routage des clés ?
5. Pourquoi un benchmark doit-il garder le payload et l'environnement constants ?
