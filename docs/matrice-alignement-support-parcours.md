# Matrice de traçabilité — Support source → Learn → Practice → Assessment

Cette matrice transforme le support présentiel en parcours autonome DATA2AI. Chaque compétence doit avoir une leçon, une activité, une preuve et un critère d’évaluation.

| Source PowerPoint | Compétence cible | Leçon Learn | Laboratoire | Preuve principale | Évaluation |
|---|---|---|---|---|---|
| Slides 20–24, 31 | Event streaming, log, offsets, pub/sub | T01 | M01 | Modèle mental et rejeu console | Quiz T01 |
| Slides 25–30, 35–39 | Brokers, KRaft, partitions, segments, rétention | T02–T03 | M01–M02 | Description de topic, quorum, rétention | Quiz + diagnostic |
| Slides 43–57 | Installation, ISR, HW, acks, dimensionnement | T03 | M02 | RF/ISR avant et après panne | TP M02 |
| Slides 59–68 | Producer, clés, idempotence, batching, compression | T04 | M03 | Callbacks, distribution partitions, benchmark | TP M03 |
| Slides 71–83 | Consumer groups, commits, offsets, lag | T04 | M04 | Assignment, commit et rejeu observés | TP M04 |
| Slides 86–95 | Avro, Registry, évolution | T05 | M05 | Writer/reader v1-v2 et preuve Registry | TP M05 |
| Slides 97–106 | Streams, KStream/KTable, fenêtres, état | T06 | M06 | TopologyTestDriver et oracle | TP M06 |
| Slides 109–116 | Connect, workers, plugins, converters | T06 | M07 | Inventaire plugin et status connecteur | TP M07 |
| Compléments opérationnels | Sécurité, métriques, diagnostic, capacité | T07 | M08 | Baseline, runbook et test de panne | Cas pratique |
| Fil rouge et catalogue TP | Architecture complète | T01–T07 | M09 | Pipeline reproductible et dossier technique | Capstone |

## Dictionnaire métier commun — première version

| Champ | Type logique | Règle |
|---|---|---|
| event_id | string / UUID | Identifiant unique de l’événement, stable lors des retries |
| event_type | string | Nom d’événement explicite, ex. OrderCreated |
| event_time | timestamp UTC | Temps métier de l’événement ; format documenté par contrat |
| order_id | string | Identifiant métier de commande |
| customer_id | string | Identifiant client ; éviter les données personnelles réelles |
| amount | decimal métier | Préciser devise et représentation ; éviter les ambiguïtés binaires |
| currency | string | Code devise explicite, ex. EUR |
| schema_version | entier ou métadonnée de contrat | Ne pas confondre avec le schema ID du registre |

Le dictionnaire sera consolidé avec les schémas et implémentations avant le capstone. Les types Avro/JSON/Java/Python doivent rester cohérents ; les conversions ne doivent pas être implicites.

## Règles de cohérence du fil rouge

- retail.orders : événements de commande, clé choisie selon le besoin d’ordre métier et documentée.
- retail.payments : événements de paiement, corrélés par order_id.
- retail.inventory : changements d’état ou mouvements de stock ; préciser la sémantique avant de choisir la compaction.
- retail.orders-enriched : sortie de traitement, contrat versionné.
- retail.orders.dlq : messages rejetés avec motif, contexte et identifiant d’origine, sans secrets.
- retail.customer-sales-5m : agrégats de fenêtre ; préciser si chaque message est un update ou un résultat final.

Les noms, clés et schémas définitifs sont figés dans un catalogue versionné avant de qualifier le capstone de bout en bout.
