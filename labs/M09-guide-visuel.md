# M09 — Capstone : Retail Real-Time Intelligence (Java)

## Mission

Concevoir, implémenter, tester et défendre un pipeline événementiel Retail basé sur Java 21 et Kafka 4.0. Le projet doit être reproductible à partir du dépôt.

## Architecture cible

```mermaid
flowchart LR
 P[Java Order Producer] --> O[retail.orders]
 O --> V[Java Validation / Enrichment]
 V --> E[retail.orders-enriched]
 E --> A[Kafka Streams Java]
 A --> R[retail.customer-sales-5m]
 O --> C[Consumer Groups]
 C --> D[retail.orders.dlq]
 X[Kafka Connect — plugin vérifié] <--> O
```

## Contrat et topics

Suivre [le catalogue de domaine](../docs/domain-event-catalog.md). La clé est choisie selon l'invariant d'ordre métier. Les montants sont représentés en unités mineures entières. Les schémas v1/v2 sont testés avec le couple Registry/serializer retenu.

## Work packages

A. Architecture et catalogue : topics, clés, partitions, RF, rétention, format, owners, données sensibles.
B. Ingestion Java : validation, callbacks, gestion d'erreur et rapport de débit.
C. Consumer groups : offsets, retry, DLQ et déduplication métier par event_id.
D. Contrats : Avro, évolution v1/v2 et résolution writer/reader.
E. Streaming : Kafka Streams Java, agrégation customer sur fenêtres de cinq minutes.
F. Connect : inventaire des plugins ; connecter seulement un plugin réellement présent.
G. Fiabilité : tests unitaires, intégration et fault scenario M02.
H. Exploitation : scripts, observabilité, runbook, nettoyage et limites.

## Tests d'acceptation

1. Infrastructure et topics disponibles.
2. Producteur publie au moins 100 événements déterministes.
3. Enregistrements invalides routés vers une quarantaine avec cause.
4. Reprise consumer après interruption sans commit démontrée.
5. Stratégie de doublon métier vérifiée.
6. Schéma v2 passe le test de compatibilité annoncé.
7. Agrégat comparé à un oracle indépendant.
8. Plugin Connect inventorié et connecteur testé, ou prérequis explicitement documenté.
9. Les tests négatifs donnent des diagnostics explicites.
10. Les preuves sont reproductibles sur VM cible.

## Livrables

Diagramme et ADR, catalogue topics/contrats, code et POM, données de test, rapports de tests, mesures, runbook et démo technique de cinq minutes.

## Barème /100

| Critère | Points |
|---|---:|
| Architecture / partitionnement | 15 |
| Producer et garanties | 15 |
| Consumer / offsets / idempotence | 15 |
| Contrats et évolution | 10 |
| Kafka Streams | 15 |
| Connect | 10 |
| Tests et exploitation | 15 |
| Documentation / défense | 5 |

Toute affirmation exactly-once, HA ou absence de perte doit être démontrée et bornée par son périmètre.
