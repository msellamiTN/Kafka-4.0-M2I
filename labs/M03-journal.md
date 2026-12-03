# M03 — Journal apprenant — Producer Java

JDK : ___ · Maven : ___ · Broker : ___ · Date : ___

## Prédictions

| Question | Prédiction | Observation | Explication |
|---|---|---|---|
| Même order_id : même partition ? | | | |
| acks=all et RF=1 : combien de copies ? | | | |
| Callback : livraison ou traitement aval ? | | | |
| Idempotence Kafka : déduplication POST ? | | | |

## Tests Maven

Commande :  
Résultat JUnit :  
Version Kafka Client observée via `mvn dependency:tree` :  

## Essai broker

Nombre d'événements :  
Callbacks réussis :  
Erreurs :  
Partition / offset observés :  

## Clé métier

Clé testée :  
Besoin d'ordre correspondant :  
Risque de partition chaude :  

## Benchmark

| Configuration | Payload | Volume | Répétition | Durée | msg/s | Observations |
|---|---:|---:|---:|---:|---:|---|
| linger=0 / none | | | 1 | | | |
| linger=0 / none | | | 2 | | | |
| linger=10 / none | | | 1 | | | |
| linger=10 / lz4 | | | 1 | | | |

## Décision métier

Comment empêcher une requête métier répétée de créer une deuxième commande ? Distinguer event_id, order_id et idempotence du protocole Kafka.
