# M09 — Guide de correction formateur

## Démonstrations obligatoires
1. Catalogue topics/keys/partitions aligné sur les invariants métier.
2. Producteur gérant erreurs et confirmations.
3. Consommateur committant après effet métier et maîtrisant les doublons.
4. DLQ avec cause exploitable et sans boucle infinie.
5. Contrats v1/v2 testés avec couple registre/sérialiseur compatible.
6. Kafka Streams Java distingué du pipeline Python.
7. Connect évalué sur plugins réellement présents.
8. Tests négatifs et runbook reproductibles.

## Barème
Reprendre les 8 critères du guide M09. Retirer les points si la preuve manque ; ne pas noter sur déclaration seule.

## Blocages
Exactly-once bout en bout non démontré ; HA avec un broker ; schéma/plugin supposé sans test ; secrets commités ; agrégat non comparé à un oracle indépendant.

## Soutenance
Où peut survenir un doublon ? Pourquoi cette clé ? Que devient un événement après grace period ? Comment prouver la reprise ? Quelle limite de VM interdit une conclusion production ?
