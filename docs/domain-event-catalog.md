# Catalogue de domaine — Retail Real-Time Intelligence

Ce catalogue est la référence pour les noms et invariants métier du capstone.

## Événement OrderCreated

| Champ | Type logique | Obligatoire | Règle |
|---|---|---:|---|
| event_id | UUID string | oui | stable lors d'un retry du même événement |
| event_type | string | oui | valeur OrderCreated |
| order_id | string | oui | identifiant métier |
| customer_id | string | oui | identifiant pseudonymisé de formation |
| amount_minor | long | oui | montant en unité mineure (centimes pour EUR) |
| currency | string | oui | code ISO 4217 |
| event_time | timestamp UTC | oui | instant métier de création |
| schema_version | int | oui | version du contrat, distincte du schema ID Registry |

## Événement PaymentAuthorized

| Champ | Type logique | Obligatoire |
|---|---|---:|
| event_id | UUID string | oui |
| payment_id | string | oui |
| order_id | string | oui |
| amount_minor | long | oui |
| currency | string | oui |
| event_time | timestamp UTC | oui |
| authorization_status | enum/string | oui |

## Topics initiaux

| Topic | Clé recommandée | Sémantique |
|---|---|---|
| retail.orders | order_id | ordre des événements d'une commande |
| retail.payments | order_id | séquencement des paiements d'une commande |
| retail.inventory | sku | séquencement des changements d'un SKU |
| retail.orders-enriched | order_id | vue enrichie d'une commande |
| retail.orders.dlq | event_id | quarantaine/diagnostic |
| retail.customer-sales-5m | customer_id + fenêtre | agrégat temporel mis à jour |

Les clés sont des décisions pédagogiques à valider avec les exigences d'ordre et de débit. L'ordre global entre partitions n'existe pas.

## Règles

- Pas de données personnelles ni d'identifiants bancaires réels.
- Montants en unités mineures entières pour éviter les ambiguïtés d'arrondi.
- `event_id` identifie une occurrence d'événement ; `order_id` identifie la commande.
- Une DLQ contient source_topic, source_partition, source_offset, event_id, error_code, error_message et rejected_at.
- Une sortie d'agrégat précise si chaque message est une mise à jour intermédiaire ou un résultat final.
