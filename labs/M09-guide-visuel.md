# M09 — Capstone : Retail Real-Time Intelligence

> Mission finale : concevoir, implémenter, tester et défendre un pipeline événementiel de marketplace.

## Architecture cible
```mermaid
flowchart LR
 G[Order Generator] --> O[retail.orders]
 O --> V[Validation / Enrichment]
 V --> E[retail.orders-enriched]
 E --> A[Window Aggregation]
 A --> R[retail.customer-sales-5m]
 P[Payments] --> PY[retail.payments]
 I[Inventory] --> IT[retail.inventory]
 V --> D[retail.orders.dlq]
 C[Kafka Connect plugin validé] <--> O
```

## Contraintes
Clé alignée sur l'entité dont l'ordre est requis ; chaque événement porte event_id/type/timestamp ; schémas versionnés ; DLQ contient cause et corrélation sans boucle infinie ; commits/retries/doublons expliqués ; Kafka Streams Java distinct du Python ; mono-broker jamais présenté comme HA.

## Étapes
A. Catalogue topics : nom, partitions, RF, clé, rétention, format, propriétaire, données sensibles, consommateurs.
B. Ingestion : commandes/paiements/stocks, callbacks, erreurs, débit, garanties.
C. Validation/DLQ : champs/types/montants/timestamps ; ajouter error_code, error_message, source_topic, event_id, rejected_at.
D. Consommation : group id versionné, commit après effet métier, idempotence.
E. Schémas : v1/v2, compatibilité, registre et sérialiseur réellement testés.
F. Streaming : agrégation client sur 5 min via Kafka Streams Java ou Python explicitement nommé.
G. Connect : inventaire plugins et configuration exécutée, ou prérequis si plugin absent.
H. Exploitation : scripts, validation, observabilité, runbook, nettoyage, limites.

## Tests d'acceptation
1. Broker et topics accessibles.
2. Producteur publie ≥100 événements déterministes.
3. Valides vers topic enrichi ; invalides vers DLQ avec cause.
4. Redémarrage sans perte de progression et doublons maîtrisés.
5. Schéma v2 passe le test annoncé.
6. Agrégat comparé à un oracle indépendant.
7. Tests négatifs (topic absent, JSON invalide, plugin absent) donnent diagnostics explicites.
8. Preuves reproductibles sur VM formateur.

## Livrables
Diagramme et ADR ; catalogue topics/contrats ; code/config/scripts/dépendances verrouillées ; tests et données ; résultats mesurés ; runbook ; démo 5 min.

## Barème /100
| Critère | Points |
|---|---:|
| Architecture/topics/partitionnement | 15 |
| Producteurs/garanties | 15 |
| Consumer groups/offsets/idempotence | 15 |
| Contrats/évolution | 10 |
| Traitement de flux | 15 |
| Connect/intégration | 10 |
| Tests/fiabilité/exploitation | 15 |
| Documentation/défense | 5 |

**Blocage :** une affirmation exactly-once, HA ou zéro perte non justifiée invalide la partie fiabilité. Distinguer garanties prouvées, hypothèses et limites.
