# M05 — Contrats d'événements, Avro Java et Apicurio Registry

**Durée cible : 3 h** · **Langage : Java 21** · **Broker : Apache Kafka 4.0.0** · **Registry : Apicurio Registry 3.0.6**

> Mission : faire évoluer le contrat `OrderCreated` sans casser les producteurs et consommateurs déjà déployés.

## Résultats d'apprentissage

À la fin du module, vous saurez :
- expliquer la sérialisation Avro binaire et le rôle du schéma writer ;
- distinguer schéma writer, reader, version de contrat et identifiant de schéma ;
- réaliser une résolution writer/reader avec Avro Java ;
- comparer les sens backward et forward sur des versions concrètes ;
- produire et consommer des records Avro avec les SerDes natifs Apicurio Registry 3 ;
- vérifier l'API et le wire format réellement utilisés ;
- distinguer compatibilité de schéma, validation métier et intégration opérationnelle.

## Architecture du laboratoire

```mermaid
flowchart LR
 P[Java Producer] -->|GenericRecord| S[Apicurio AvroKafkaSerializer]
 S --> R[Apicurio Registry 3.0.6]
 S --> K[Kafka 4.0 topic retail.orders-avro]
 K --> D[Apicurio AvroKafkaDeserializer]
 R --> D
 D --> C[Java Consumer]
```

Le Registry est un service séparé des brokers Kafka. Le profil Docker est local et utilise le stockage mémoire ; il sert à l'apprentissage, pas à la persistance de production.

## 1. Lire les schémas

Depuis la racine :

```bash
cat schemas/order-v1.avsc
cat schemas/order-v2.avsc
cat schemas/order-incompatible.avsc
```

Le contrat commun est décrit dans [le catalogue Retail](../docs/domain-event-catalog.md). Les champs essentiels sont :
- `event_id` : identifiant stable de l'occurrence d'événement ;
- `order_id` : identifiant métier de commande et clé Kafka de cette démonstration ;
- `customer_id` : client ;
- `amount_minor` : montant entier en centimes EUR ;
- `event_time` : instant métier ISO-8601 UTC ;
- `schema_version` : version fonctionnelle du contrat, pas le schema ID du Registry.

### Evolution v1 → v2

v1 contient les champs de base. v2 ajoute :

```json
{"name":"channel","type":["null","string"],"default":null}
```

Le nouveau lecteur peut donc fournir `null` lorsqu'il lit un record v1 qui n'avait pas ce champ. Ce résultat s'explique par la résolution Avro ; il ne suffit pas à conclure à la compatibilité globale d'un registre.

Le schéma incompatible modifie `amount_minor` de `long` à `string`, ce qui rend la résolution incompatible pour ce scénario.

## 2. Tester la résolution writer/reader sans broker

```bash
cd java/schema-avro
mvn test
```

Les tests unitaires couvrent trois scénarios :
1. writer v1 → reader v2 : `channel == null` ;
2. writer v2 → reader v1 : le champ additionnel est ignoré ;
3. writer v1 → reader incompatible : la résolution échoue.

**Ce que ce test prouve :** le comportement de la bibliothèque Apache Avro avec ces schémas précis.  
**Ce qu'il ne prouve pas :** la politique de compatibilité du Registry, le wire format Kafka, ni le démarrage des services.

## 3. Démarrer Kafka et Apicurio Registry 3.0.6

Depuis la racine du dépôt :

```bash
docker compose up -d
docker compose --profile integration up -d schema-registry
docker compose ps
curl -sS http://localhost:8081/apis | jq .
```

Le client Java de ce module utilise l'API core Registry v3 :

```text
http://localhost:8081/apis/registry/v3
```

Ne pas confondre cette API native Apicurio avec le point de compatibilité Confluent. Le cours choisit volontairement le serializer/deserializer natif Apicurio 3.

Le service du Compose est une image mémoire : les artefacts enregistrés peuvent disparaître au redémarrage du conteneur. C'est un choix local d'atelier, non une architecture de production.

## 4. Créer le topic Avro

```bash
docker exec kafka /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka:29092 \
  --create --if-not-exists \
  --topic retail.orders-avro \
  --partitions 3 --replication-factor 1
```

RF=1 est la configuration du Compose local. Elle ne démontre ni réplication ni tolérance à la panne.

## 5. Produire des records Avro avec Java

```bash
cd java/schema-avro
SCHEMA_REGISTRY_URL=http://localhost:8081/apis/registry/v3 \
  mvn exec:java \
  -Dexec.mainClass=com.data2ai.academy.avro.AvroOrdersProducer \
  -Dexec.args="10"
```

Le projet utilise :
- `io.apicurio.registry.serde.avro.AvroKafkaSerializer` ;
- `apicurio.registry.url` ;
- `apicurio.registry.auto-register=true` pour le laboratoire ;
- `GenericRecord` construit depuis le schéma v1.

L'auto-enregistrement facilite l'atelier. En production, préférer une validation et un enregistrement contrôlés par CI/CD, des permissions dédiées et une politique de compatibilité explicitement définie.

## 6. Consommer les records Avro

Dans un autre terminal :

```bash
cd java/schema-avro
SCHEMA_REGISTRY_URL=http://localhost:8081/apis/registry/v3 \
  KAFKA_GROUP_ID=retail-avro-consumer-v1 \
  mvn exec:java \
  -Dexec.mainClass=com.data2ai.academy.avro.AvroOrdersConsumer \
  -Dexec.args="10"
```

Le deserializer natif Apicurio récupère le schéma à partir des métadonnées d'identification du format choisi. Producteur et consommateur doivent utiliser un client compatible, le même Registry, les mêmes paramètres de wire format et des droits d'accès appropriés.

## 7. Explorer le Registry

Explorer les APIs disponibles :

```bash
curl -sS http://localhost:8081/apis | jq .
curl -sS http://localhost:8081/apis/registry/v3 | jq .
```

Utiliser la documentation de la version 3.0.6 pour retrouver les routes de recherche des artefacts et des versions. Ne pas copier des endpoints Confluent `/subjects` dans un client natif Apicurio sans avoir choisi explicitement le mode de compatibilité correspondant.

## 8. Comprendre les politiques de compatibilité

Les directions classiques :
- **Backward** : un nouveau lecteur peut lire les données écrites avec un ancien schéma.
- **Forward** : un ancien lecteur peut lire des données écrites avec un nouveau schéma.
- **Full** : les deux directions sont visées.
- **Transitive** : la vérification porte également sur plusieurs versions antérieures, selon le moteur et la configuration.

Le mode du Registry et sa portée doivent être vérifiés sur le serveur réellement utilisé. Les tests writer/reader Avro ne remplacent pas la vérification de la règle configurée dans Apicurio.

## 9. Questions de raisonnement

1. Pourquoi un schéma Avro n'est-il pas inclus en clair dans chaque record ?
2. Quelle information est nécessaire au lecteur pour résoudre le payload ?
3. Pourquoi `channel` peut-il être absent en v1 et recevoir `null` pour un reader v2 ?
4. Pourquoi le changement `long → string` de `amount_minor` est-il incompatible dans ce test ?
5. Pourquoi un schéma compatible peut-il encore contenir une valeur métier invalide (devise, montant, horodatage) ?
6. Pourquoi un identifiant de schéma n'est-il pas la même chose que `schema_version` dans l'événement ?

## 10. Livrables

- Schémas v1, v2 et incompatible ;
- rapport `mvn test` ;
- sortie du producteur et du consommateur ;
- configuration effective Registry/serializer ;
- preuve de présence des artefacts dans le Registry ;
- matrice writer/reader ;
- note de migration v1 → v2 et limites de l'environnement mémoire.

## Statut des validations

Le dépôt contient les tests Avro et le code d'intégration Java. La validation unitaire nécessite Maven ; le test de bout en bout nécessite le démarrage des conteneurs Kafka et Apicurio. Ne pas déclarer ces tests passés avant leur exécution sur l'environnement ciblé.
