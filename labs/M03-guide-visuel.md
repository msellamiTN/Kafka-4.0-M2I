# M03 — Producteurs Kafka avec Python

**Durée : 3 h 30** · **Client :** confluent-kafka-python

> Mission Retail : publier des événements de commande traçables, choisir une clé métier, comprendre les garanties de livraison et mesurer le débit sans confondre soumission locale et confirmation du broker.

## Objectifs et critères de réussite

À la fin du module, vous devez savoir configurer un producteur, choisir une clé métier, expliquer acks/idempotence/retries, traiter les callbacks et les files pleines, mesurer le débit et diagnostiquer un échec.

**Acceptation :** le nombre soumis correspond au nombre de callbacks réussis, aucun message ne reste en attente après flush, la distribution par partition est conservée et un rapport de mesure reproductible est remis.

## 1. Préparer l'environnement

Depuis la racine du dépôt :

~~~bash
docker compose up -d --build
docker compose ps
docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --create --if-not-exists --topic retail.orders --partitions 3 --replication-factor 1
python -m pip install -r requirements.txt
python -c "import confluent_kafka; print(confluent_kafka.version())"
~~~

| Exécution Python | Bootstrap |
|---|---|
| Terminal de l'hôte | localhost:9092 |
| Conteneur du réseau Compose | kafka:29092 |
| Jupyter du Compose | kafka:29092 |

PowerShell : `$env:KAFKA_BOOTSTRAP_SERVERS = "localhost:9092"`. Linux/macOS : `export KAFKA_BOOTSTRAP_SERVERS=localhost:9092`.

**Limite :** le Compose de base est mono-broker, RF=1. Il ne démontre ni réplication ni tolérance aux pannes. Pour ces expériences, utilisez le cluster trois nœuds du M02.

## 2. Prédire avant d'exécuter

Consignez vos réponses dans le journal :
1. Deux événements avec la même clé vont-ils dans la même partition ?
2. Deux clés différentes vont-elles nécessairement dans deux partitions différentes ?
3. acks=all sur RF=1 signifie-t-il trois copies ?
4. Le callback signifie-t-il que le consommateur a traité la commande ?
5. Le débit mesuré avec acks=0 est-il confirmé par le broker ?

## 3. Lire le producteur

Fichier : `src/producers/orders_producer.py`.

Le producteur génère event_id, order_id, customer_id, amount, currency et event_time UTC. Configuration par défaut : acks=all, enable.idempotence=true, compression=lz4, linger.ms=20 et batch.size=32768.

- bootstrap.servers sert à découvrir le cluster.
- client.id facilite l'identification et l'observabilité.
- acks=all attend l'accusé des réplicas actuellement in-sync ; la garantie dépend de RF et min.insync.replicas.
- enable.idempotence protège contre certains doublons dus aux retries du producteur Kafka ; ce n'est pas une unicité métier.
- linger.ms ajoute un délai de regroupement ; batch.size est une cible par partition.
- compression échange CPU et volume réseau/disque.
- poll sert les callbacks ; flush attend les messages en attente jusqu'au timeout.

Un callback de livraison n'est pas un accusé de traitement métier par le consommateur.

## 4. Exécuter et observer

~~~bash
python src/producers/orders_producer.py
~~~

Le script affiche un résumé JSON : demandé, soumis, callbacks réussis, erreurs, messages restant après flush, durée, débit et distribution par partition.

Inspecter le topic :

~~~bash
docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --describe --topic retail.orders
~~~

Dans Kafka UI (http://localhost:8080), ouvrez le cluster data2ai-local, puis retail.orders. Inspectez les clés, partitions et payloads. Les offsets sont variables : ne les comparez pas à une valeur fixe.

## 5. Clé métier et ordre

Le script utilise order_id par défaut : les événements d'une même commande sont dirigés vers la même partition, dans le cadre du partitionneur et du nombre de partitions considérés.

~~~bash
python src/producers/orders_producer.py --count 1000 --key-field customer_id
~~~

customer_id favorise l'ordre par client mais peut créer une partition chaude. Des clés différentes peuvent aboutir à la même partition. L'ordre est garanti dans une partition, pas globalement. Augmenter le nombre de partitions peut modifier le routage futur ; les anciens enregistrements ne sont pas redistribués.

## 6. Garanties de livraison

| acks | Comportement | Limite |
|---|---|---|
| 0 | N'attend pas d'accusé broker | Pas de confirmation broker |
| 1 | Attend l'accusé du leader | Risque si leader tombe avant réplication |
| all | Attend les ISR courants | Dépend de RF et min.insync.replicas |

Sur RF=1, acks=all ne crée aucune copie supplémentaire.

~~~bash
python src/producers/orders_producer.py --acks 1 --no-idempotence --count 100
python src/producers/orders_producer.py --acks 0 --no-idempotence --count 100
~~~

Le script interdit idempotence activée avec acks différent de all. Pour observer RF et min ISR, utilisez le cluster M02 : si l'ISR passe sous le seuil, les écritures acks=all peuvent être rejetées.

## 7. Idempotence technique et métier

L'idempotence Kafka évite certains doublons dus aux retries internes d'un producteur idempotent. Elle ne garantit pas qu'une commande métier ne soit jamais soumise deux fois par un utilisateur, un service amont ou deux exécutions indépendantes. L'unicité métier exige une clé d'idempotence et une déduplication/contrainte dans le système qui matérialise l'effet métier.

La garantie du producteur ne rend pas atomique une opération SQL ou HTTP externe. L'atomicité entre Kafka et un système externe nécessite un mécanisme adapté.

## 8. Atelier de mesure — 10 000 événements

Exécuter séparément, dans le même environnement :

~~~bash
python src/producers/orders_producer.py --count 10000 --linger-ms 0 --compression none
python src/producers/orders_producer.py --count 10000 --linger-ms 20 --compression none
python src/producers/orders_producer.py --count 10000 --linger-ms 20 --compression lz4
python src/producers/orders_producer.py --count 10000 --linger-ms 20 --compression zstd
~~~

Documenter volume, taille du payload, partitions, acks, idempotence, compression, linger, batch, durée, débit, erreurs, CPU et mémoire si disponibles. Faire un échauffement puis au moins trois répétitions. Comparer médiane et dispersion ; modifier un paramètre à la fois.

Le débit affiché est le nombre soumis divisé par le temps jusqu'à la fin de flush. Avec acks=0, ce n'est pas un débit confirmé par le broker.

## 9. Dépannage

| Symptôme | Diagnostic |
|---|---|
| Connection refused | Hôte : 9092 ; réseau Compose : 29092 ; vérifier docker compose ps |
| Unknown topic | Vérifier le nom et kafka-topics.sh --list |
| Callbacks absents | Vérifier poll et flush |
| BufferError | File locale pleine : poll pour servir les callbacks |
| flush non nul | Examiner broker, réseau, timeout et erreurs callback |
| acks=all refusé | Vérifier ISR et min.insync.replicas dans M02 |

Ne masquez pas les exceptions et ne supprimez pas silencieusement les messages en échec.

## 10. Défi autonome

Concevoir une configuration de production : clé métier, RF/min ISR/acks, idempotence, timeouts, retries, traitement des erreurs, métriques et alertes. Préciser les garanties réellement obtenues et celles qui restent à construire côté consommateur/base de données.

## 11. Nettoyage et preuves

Ne supprimez retail.orders qu'après les modules qui le réutilisent. Preuves attendues : describe du topic, résumé JSON, captures Kafka UI, tableau de mesure, réponses aux prédictions, diagnostic d'une erreur et fiche d'architecture.

**Statut :** la validation locale couvre syntaxe et tests unitaires sans broker. Le test réel de livraison nécessite un broker actif dans l'environnement de formation.
