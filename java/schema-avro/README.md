# M05 — Avro Java et Apicurio Registry

## Objectif

Comprendre l'encodage Avro, la résolution entre schéma writer et reader, puis produire/lire des messages Kafka dont le schéma est géré par Apicurio Registry 3.0.6.

## 1. Tests Avro sans serveur Registry

```bash
cd java/schema-avro
mvn test
```

Les tests utilisent les schémas de `src/main/resources/avro` et valident :
- writer v1 → reader v2 : le champ `channel` reçoit sa valeur par défaut `null` ;
- writer v2 → reader v1 : le champ additionnel est ignoré ;
- changement incompatible `amount_minor: long → string` : la résolution échoue.

Ces tests vérifient la résolution Avro. Ils ne prouvent pas le comportement du registre.

## 2. Démarrer Kafka et Apicurio Registry

Depuis la racine du dépôt :
```bash
docker compose up -d
docker compose --profile integration up -d schema-registry
curl -sS http://localhost:8081/apis | jq .
```

L'API core Registry v3 utilisée par le client est `/apis/registry/v3`. L'image du dépôt est Apicurio Registry 3.0.6. Le stockage mémoire est adapté au TP local ; son état n'est pas persistant après redémarrage du service.

## 3. Produire des messages Avro

```bash
docker exec kafka /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka:29092 --create --if-not-exists \
  --topic retail.orders-avro --partitions 3 --replication-factor 1

cd java/schema-avro
SCHEMA_REGISTRY_URL=http://localhost:8081/apis/registry/v3 \
  mvn exec:java -Dexec.mainClass=com.data2ai.academy.avro.AvroOrdersProducer \
  -Dexec.args="10"
```

Le producteur utilise `AvroKafkaSerializer` Apicurio et l'auto-enregistrement est activé pour l'exercice. En production, enregistrer et vérifier les schémas par CI/CD, puis désactiver l'enregistrement implicite côté producteur.

## 4. Consommer

Dans un autre terminal :
```bash
cd java/schema-avro
SCHEMA_REGISTRY_URL=http://localhost:8081/apis/registry/v3 \
  mvn exec:java -Dexec.mainClass=com.data2ai.academy.avro.AvroOrdersConsumer \
  -Dexec.args="10"
```

Le consommateur utilise `AvroKafkaDeserializer` et retrouve le schéma grâce à l'identifiant embarqué dans le message. Producteur et consommateur doivent utiliser le même emplacement Registry et la même configuration de wire format.

## 5. Questions de raisonnement

- Pourquoi un schéma reader différent peut-il lire des données writer plus anciennes ?
- Pourquoi une valeur par défaut est-elle requise lors de l'ajout d'un champ dans ce scénario backward ?
- Pourquoi compatibilité de schéma ne signifie-t-elle pas validité métier ?
- Pourquoi un message Avro binaire n'est-il pas lisible comme JSON brut ?

## Limites de validation

Le lancement des tests `mvn test` est la validation unitaire. Le scénario Registry/Kafka est une validation d'intégration à exécuter sur la VM. Il n'est pas présenté comme exécuté tant que les services et interactions n'ont pas été réellement testés.
