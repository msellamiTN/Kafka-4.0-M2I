# M04 — Corrigé formateur

## Résultats attendus
- Membres d'un même groupe se partagent les partitions ; groupes différents progressent indépendamment.
- Une partition donnée est attribuée à un seul membre actif d'un groupe à un instant donné.
- auto.offset.reset s'applique uniquement sans offset committé valide.
- Commit après traitement : doublon possible après crash entre effet métier et commit.
- Commit avant traitement : perte possible après crash entre commit et effet métier.
- Effet externe : clé idempotente, contrainte unique/upsert ou transaction coordonnée adaptée.

## Démonstration
Afficher consumer-groups --describe avant/après ajout puis arrêt d'un membre. Demander d'expliquer l'affectation.

## Barème /25
Groupes (5), offsets (5), rebalance (5), scénario crash (5), idempotence métier (5).

## À refuser
« Kafka ne livre jamais deux fois » ; « earliest force toujours la relecture » ; « commit Kafka rend l'écriture SQL atomique ».
