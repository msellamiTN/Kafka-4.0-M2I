# M03 — Journal apprenant

Nom :  
Date :  
OS / environnement :  
Version Python :  
Version confluent-kafka :  
Bootstrap :

## 1. Prédictions

| Question | Prédiction | Observation | Explication |
|---|---|---|---|
| Même clé, même partition ? | | | |
| Clés différentes, partitions différentes ? | | | |
| acks=all avec RF=1 = trois copies ? | | | |
| Callback = traitement métier terminé ? | | | |
| Débit acks=0 = débit confirmé ? | | | |

## 2. Environnement

- [ ] Compose démarré
- [ ] Topic retail.orders présent avec 3 partitions
- [ ] Dépendance installée
- [ ] Version client notée
- [ ] Kafka UI accessible

Sortie utile :
~~~text
À compléter
~~~

## 3. Producteur de référence

Commande : `python src/producers/orders_producer.py`

Résumé JSON :
~~~json
{}
~~~

Nombre demandé :  
Soumis :  
Callbacks réussis :  
Erreurs :  
Messages restant après flush :  
Durée / débit :  
Distribution par partition :

## 4. Clé métier

| Essai | Champ | Volume | Distribution observée |
|---|---|---:|---|
| A | order_id | | |
| B | customer_id | | |

Justifier la clé au regard du besoin métier.

## 5. Garanties

| Essai | acks | Idempotence | Résultat et limites |
|---|---|---|---|
| A | all | true | |
| B | 1 | false | |
| C | 0 | false | |

Pourquoi ces résultats ne prouvent-ils pas à eux seuls durabilité et absence de doublons métier ?

## 6. Benchmark

Environnement matériel / CPU / mémoire :

| Essai | count | linger | compression | répétition | durée (s) | msg/s | erreurs |
|---|---:|---:|---|---:|---:|---:|---:|
| Échauffement | | | | 0 | | | |
| A | 10000 | 0 | none | 1 | | | |
| A | 10000 | 0 | none | 2 | | | |
| A | 10000 | 0 | none | 3 | | | |
| B | 10000 | 20 | none | 1 | | | |
| C | 10000 | 20 | lz4 | 1 | | | |
| D | 10000 | 20 | zstd | 1 | | | |

Analyser médiane, dispersion, CPU, latence et limites.

## 7. Diagnostic

| Symptôme | Fait observé | Hypothèse | Test discriminant | Correction |
|---|---|---|---|---|
| | | | | |

## 8. Défi d'architecture

Clé retenue :  
RF / min ISR / acks :  
Idempotence producteur :  
Déduplication métier :  
Gestion des erreurs :  
Observabilité :  
Limites :

## 9. Auto-évaluation

Score : 0 non acquis · 1 avec aide · 2 autonome · 3 expliquer et diagnostiquer.

| Compétence | Score /3 | Preuve |
|---|---:|---|
| Configurer un producteur | | |
| Choisir une clé métier | | |
| Expliquer acks / ISR | | |
| Distinguer idempotence technique et métier | | |
| Traiter callbacks et erreurs | | |
| Benchmark reproductible | | |
| Diagnostiquer un échec | | |

Question de synthèse : quelle garantie votre configuration apporte-t-elle réellement, et laquelle n'apporte-t-elle pas ?
