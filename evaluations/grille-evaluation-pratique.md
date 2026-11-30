# Grille d'évaluation — raisonnement et pratique Kafka

Cette grille s'applique aux défis M01–M08 et au capstone M09. Noter une compétence démontrée, pas le nombre de commandes exécutées.

| Dimension | Débutant (0–1) | Opérationnel (2–3) | Maîtrisé (4) |
|---|---|---|---|
| Cadrage | Reformule peu le besoin | Identifie besoin et contraintes | Formalise critères, risques et périmètre |
| Prédiction | Aucune prédiction | Prédit le résultat nominal | Prédit aussi les cas limites et conditions |
| Expérimentation | Modifie plusieurs variables | Test contrôlé | Expérience reproductible et bien isolée |
| Observation | Affirme sans preuve | Produit logs/commandes | Corrèle plusieurs signaux pertinents |
| Diagnostic | Devine la cause | Vérifie des hypothèses | Écarte les causes par preuves |
| Décision | Choix non justifié | Compare deux options | Argumente compromis et conséquences |
| Validation | Démo manuelle | Test reproductible | Assertions positives, négatives et limites |
| Communication | Résultat sans contexte | Explication compréhensible | Schéma/runbook/ADR réutilisable |

**Score :** 32 points maximum.

- 0–12 : reprendre les fondamentaux et refaire les expériences guidées.
- 13–21 : progression en cours ; refaire un défi de diagnostic sans tutoriel.
- 22–27 : opérationnel ; consolider les cas limites.
- 28–32 : maîtrise démontrée sur le périmètre testé.

## Critères bloquants

Quel que soit le score, la compétence n'est pas validée si l'apprenant :
- confond ordre par partition et ordre global ;
- présente un cluster mono-broker comme hautement disponible ;
- confond client Python et Kafka Streams ;
- affirme que l'exactly-once couvre automatiquement une base externe ;
- ne peut pas reproduire ou expliquer la preuve présentée.

## Preuves minimales à remettre

1. Journal prédiction / observation / explication / décision.
2. Commandes exécutées et sorties utiles (sans secrets).
3. Test ou assertion reproductible.
4. Schéma ou note de décision.
5. Limites connues et proposition du prochain test.
