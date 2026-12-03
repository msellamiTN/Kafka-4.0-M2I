# M03 — Producer Java natif

## Prérequis
JDK 21, Maven, Kafka 4.0.0 démarré. Depuis la racine, créer `retail.orders` avec trois partitions.

## Compiler et tester
```bash
cd java/producer-basic
mvn test
mvn package
```

## Produire
Depuis la racine du dépôt ou le dossier du projet :
```bash
KAFKA_BOOTSTRAP_SERVERS=localhost:9092 java -jar target/producer-basic-1.0.0.jar 100
```
Pour un lancement Maven après compilation :
```bash
mvn -q exec:java -Dexec.mainClass=com.data2ai.academy.producer.OrdersProducer -Dexec.args="100"
```
Le jar exécutable n'est pas encore activé dans ce POM : utiliser le classpath Maven ou ajouter le plugin exec au projet avant de compter sur cette commande. La commande supportée à ce stade est `mvn test` puis `mvn exec:java` après ajout du plugin.

## Observations
Chaque événement est publié avec `order_id` comme clé. Le callback affiche topic, partition et offset. Le modèle utilise `amount_minor` en centimes. Le compteur de callback mesure la livraison confirmée au client, pas le traitement par un consumer.

