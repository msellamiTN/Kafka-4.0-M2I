# Audit pédagogique et technique du support « Apache Kafka 4.0 »

**Source :** présentation PowerPoint « Apache Kafka 4.pptx », 118 pages, fournie pour l’enrichissement du parcours DATA2AI Academy.  
**Usage :** référence pédagogique et inventaire de couverture ; ce document n’est pas une certification de chaque commande ou affirmation du support.

## 1. Apports à préserver

Le support présente une progression cohérente :
- M1 : event streaming, log, topics, partitions, rétention, KRaft et nouveautés 4.0 ;
- M2 : installation, architecture, ISR, acks, dimensionnement et cluster trois nœuds ;
- M3 : producteurs, clés, partitionnement, idempotence, batching et compression ;
- M4 : groupes, rebalances, offsets, commits, fetch et lag ;
- M5 : Avro, schémas, Registry et évolution ;
- M6 : Kafka Streams, KStream/KTable, état, fenêtres et tests ;
- M7 : Kafka Connect, workers, plugins, converters, SMT et REST.

Le fil rouge orders → revenue → PostgreSQL, les questions de quiz, les critères de TP et les checklists formateur sont de bons éléments à réutiliser.

## 2. Écarts de format

| Élément | Support | Parcours DATA2AI | Décision |
|---|---|---|---|
| Durée | 2 jours / 14 h | 30–35 h environ, auto-rythmé | Garder le support comme parcours accéléré, recalibrer les durées autonomes par essais chronométrés |
| Public | Java, Linux, ops, architectes | Python/Linux, Java pour Streams | Déclarer les prérequis par parcours et par langage |
| TP cluster | 3 nœuds | Compose mono-broker + Compose M02 séparé | Conserver la séparation ; ne pas faire passer le Compose de base pour un cluster HA |
| Producteur/consommateur | Java | Python confluent-kafka | Expliquer la différence de client et de syntaxe ; ajouter éventuellement un parcours Java séparé |
| Schema Registry | Confluent | Apicurio 3.0.6 en profil integration | Choisir une voie vérifiée, avec API, wire format et sérialiseur compatibles |
| Connect JDBC | JDBC Sink Confluent | Image Debezium Connect 3.0 | Inventorier les plugins présents ; remplacer la promesse JDBC par un connecteur réellement installé ou ajouter une image/plugin dédié et validé |
| Capstone | Agrégat CA/minute dans PostgreSQL | Retail multi-domaines | Unifier le dictionnaire métier et définir un seul scénario final traçable |

## 3. Points techniques à préciser

### KRaft et migration
Le support présente une migration ZooKeeper → KRaft en plusieurs étapes via Kafka 3.9. Elle doit être enseignée comme une procédure dépendante de la version source, de la configuration, du mode de déploiement et des prérequis. Ne pas transformer le schéma en recette universelle. Distinguer l’installation neuve Kafka 4.0 de la migration d’un cluster existant, avec préflight, sauvegardes, compatibilité clients/outils, critères de bascule et plan de retour arrière applicable.

### Durabilité et réplication
Raisonner conjointement sur facteur de réplication, ISR, min.insync.replicas, acks, élection de leader et disponibilité du quorum KRaft. L’effet d’une panne dépend de l’état de l’ISR, du leader, du quorum de contrôleurs et du type d’opération. Une panne de broker n’est pas un test complet de reprise après sinistre.

### Producteur et ordre
Une clé stable peut router les enregistrements vers une même partition, sous réserve de la configuration/du partitionneur et du nombre de partitions. L’ordre reste une propriété de partition. L’ajout de partitions peut changer le routage d’une clé et ne redistribue pas les anciens enregistrements. L’idempotence ne déduplique pas deux événements métier distincts contenant le même order_id.

### Consommateur et commits
Distinguer position locale, offset stocké par le client et offset committé dans Kafka. Le commit après traitement expose à une relecture si le processus tombe après l’effet et avant le commit ; le commit avant traitement expose à une perte d’effet. Le choix d’une stratégie inclut l’idempotence du système aval et la gestion des erreurs/DLQ.

### Avro et Schema Registry
Le support introduit les schémas Avro, les sujets, versions et modes de compatibilité. Le cours doit approfondir :
- résolution Avro entre schéma writer et reader ;
- union et valeur par défaut, avec attention à l’ordre des branches ;
- compatibilité backward/forward/full et variantes transitive ;
- différence entre compatibilité technique et invariants métier ;
- stratégie de déploiement producteur/consommateur ;
- distinction entre identifiant de schéma, version de subject et wire format ;
- preuve du couple Registry + client serializer/deserializer exact.

L’ajout d’un champ avec valeur par défaut n’est pas une règle universelle qui rend tout changement compatible dans tous les sens. La direction de lecture, le type, les valeurs par défaut et la politique effective doivent être examinés.

### Kafka Streams
Conserver Java comme langage du module Streams. Ajouter des tests de topologie avec TopologyTestDriver, des données déterministes, des cas tardifs et un oracle indépendant. Distinguer event time, processing time, ingestion time, fenêtre, grace period, émission et sémantique de mise à jour. Les garanties exactly-once concernent les opérations Kafka intégrées au mécanisme transactionnel, pas les systèmes externes.

### Kafka Connect
Le worker, le plugin, le converter et le connecteur sont des couches différentes. Le démarrage de Connect ne prouve pas que le JDBC Sink est installé. Le parcours exécute l’inventaire REST des plugins et conditionne les TP à ce résultat. Décrire le mode standalone/distributed selon l’image et les propriétés exactes utilisées. Ne pas réutiliser sans vérification les paramètres d’une autre distribution.

## 4. Décisions d’architecture pédagogique

1. Garder un seul fil rouge Retail : commandes, paiements, stocks, clients.
2. Définir un dictionnaire commun : event_id, event_type, order_id, customer_id, event_time, montant avec unité explicite, devise et version de contrat.
3. Définir un catalogue des topics : clé, partitions, RF, rétention, format, producteurs, consommateurs, sensibilité et propriétaire.
4. Garder Python pour Producer/Consumer et Java pour Kafka Streams ; nommer explicitement les deux parcours.
5. Traiter Schema Registry et Kafka Connect comme intégrations à valider, pas comme composants garantis par le seul docker compose up.
6. Séparer environnement mono-broker de démarrage et environnement multi-brokers de réplication.
7. Relier chaque leçon à un laboratoire, une preuve, un quiz, un corrigé formateur et un statut de test.

## 5. Plan d’enrichissement

| Lot | Contenu | Critère de sortie |
|---|---|---|
| Q0 | Standard qualité, audit source, matrice de couverture | règles et écarts documentés |
| Q1 | Architecture Learn/Practice, progression et fil rouge unifiés | liens et objectifs cohérents |
| Q2 | Modules M01–M04 | théorie, guides, journaux, code, tests, corrigés cohérents |
| Q3 | M05 Avro/Registry | tests writer/reader et intégration Registry documentée |
| Q4 | M06 Streams | projet Java testable, fenêtres et résultats reproductibles |
| Q5 | M07 Connect | plugin réel inventorié, connecteur réellement testé |
| Q6 | M08 sécurité, observabilité, capacité, runbooks | procédures et critères de diagnostic |
| Q7 | M09 capstone | tests d’acceptation bout en bout et défense |
| Q8 | Publication | contrôle liens, versions, dépendances, CI, accessibilité et release notes |

## 6. Limites de cet audit

L’audit compare le contenu extrait de la présentation aux fichiers du dépôt inspectés. Il ne prétend pas que les services Docker ont été démarrés, que les plugins sont installés, ni que les laboratoires ont été exécutés sur la VM apprenant. Ces preuves doivent être produites dans les environnements concernés.
