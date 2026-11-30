# M05 — Corrigé formateur

## Résultats attendus
Avro définit un schéma typé ; résolution reader/writer gouverne la lecture. Un champ ajouté avec union null et défaut null est souvent compatible selon le sens, mais l'apprenant doit expliciter writer/reader et policy. La compatibilité du registre n'est pas la validité métier. Apicurio et Confluent ne sont pas interchangeables sans mode API/wire format/serializer explicite.

## Gate formateur
Démarrer l'image exacte, relever version/API et tester producer+consumer compatibles. Si le couple serializer/registre n'est pas vérifié, marquer l'intégration bloquée par prérequis, pas réussie.

## Barème /25
Schéma (5), migration v1/v2 (5), règle compatibilité (5), preuve interopérabilité (5), limites (5).

## Erreurs bloquantes
Confondre JSON et Avro binary ; dire tout champ optionnel compatible dans tous les sens ; confondre endpoint registre et Schema Registry compatible Confluent.
