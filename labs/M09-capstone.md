# M09 — Projet intégrateur : Retail Real-Time Intelligence

**Durée :** 5 h — **Mission :** livrer une plateforme événementielle de bout en bout.

## Pipeline attendu
Générateur de commandes → `retail.orders` → consommateur/processeur validant → `retail.orders-enriched` → agrégation → sortie analytique. Ajouter événements de paiement et de stock, contrats de schéma, stratégie DLQ et une intégration Connect.

## Livrables
- Diagramme d'architecture et catalogue des topics/contrats.
- Compose et instructions reproductibles.
- Code producteur et consommateur.
- Schémas et note d'évolution.
- Traitement Kafka Streams Java ou processeur Python correctement nommé.
- Configuration Connect et preuve des plugins disponibles.
- Tests automatisés et résultats.
- Runbook d'incident/reprise.
- Démonstration technique de cinq minutes.

## Barème sur 100
| Critère | Points |
|---|---:|
| Architecture et conception des topics | 15 |
| Producteur et gestion de livraison | 15 |
| Consumer groups, offsets, idempotence | 15 |
| Contrats et évolution des schémas | 10 |
| Traitement de flux | 15 |
| Intégration Connect | 10 |
| Fiabilité, tests et dépannage | 15 |
| Documentation et démonstration | 5 |

**Critère éliminatoire :** expliquer précisément les garanties réellement fournies par le système conçu.
