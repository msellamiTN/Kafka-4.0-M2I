# M04 — Journal apprenant

Nom :  
Date :  
Environnement :  
Version Python / confluent-kafka :  

## 1. Prédictions

| Question | Prédiction | Résultat observé | Explication |
|---|---|---|---|
| Deux membres, trois partitions | | | |
| Deux groupes différents | | | |
| Quatre membres, trois partitions | | | |
| auto.offset.reset=earliest | | | |
| Crash après traitement avant commit | | | |

## 2. Exécution initiale

Commande utilisée :  
Topic :  
Group ID :  
Nombre de messages traités :  
Nombre de commits :  

Sortie du consommateur :
~~~text
À compléter
~~~

Sortie de `kafka-consumer-groups --describe` :
~~~text
À compléter
~~~

## 3. Affectation

| Essai | Membres | Partitions | Affectation observée |
|---|---:|---:|---|
| A | 1 | 3 | |
| B | 2 | 3 | |
| C | 4 | 3 | |
| D | 1 dans chaque groupe, 2 groupes | 3 | |

Expliquez pourquoi les groupes indépendants peuvent lire les mêmes messages.

## 4. Rebalance

Événement déclencheur :  
État avant :  
État après :  
Durée / symptômes :  
Diagnostic :

## 5. Fenêtre de panne et rejeu

Group ID :  
Event ID traité avant interruption :  
Offset / partition :  
Le commit avait-il eu lieu ?  
Event ID après redémarrage :  
Pourquoi ce comportement est-il possible ?

## 6. Stratégie d'idempotence métier

- Clé d'idempotence :
- Contrainte unique / upsert / inbox :
- Frontière transactionnelle :
- Traitement des événements invalides :
- Retry borné / DLQ :
- Limites restantes :

## 7. Diagnostic du lag

| Partition | Current offset | Log end offset | Lag |
|---|---:|---:|---:|
| 0 | | | |
| 1 | | | |
| 2 | | | |

Hypothèses si le lag augmente :  
Test discriminant :  
Action retenue :

## 8. Auto-évaluation

Score : 0 non acquis · 1 avec aide · 2 autonome · 3 expliquer et diagnostiquer.

| Compétence | Score /3 | Preuve |
|---|---:|---|
| Expliquer consumer group | | |
| Interpréter offsets et lag | | |
| Décrire un rebalance | | |
| Choisir une stratégie de commit | | |
| Reproduire un rejeu | | |
| Concevoir une déduplication métier | | |

Question de synthèse : comment garantissez-vous qu'un rejeu Kafka ne provoque pas deux fois le même effet métier ?
