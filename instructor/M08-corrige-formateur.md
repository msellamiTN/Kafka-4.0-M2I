# M08 — Corrigé formateur

## Diagnostic du lag
Un lag global ne suffit pas. Comparer les partitions. Une partition huit fois plus chargée suggère une clé chaude ou distribution déséquilibrée ; confirmer par volume/clé et débit de traitement. Ajouter des consommateurs ne résout pas une partition unique saturée.

## Attendus
Baseline avant modification ; corrélation temporelle ; distinction débit/latence/erreurs/retries/rebalances/lag ; action réversible ; mesure après action ; risque résiduel. Pas d'affirmation HA sur Compose mono-broker.

## Barème /25
Mesures (5), hypothèses discriminantes (5), expérimentation (5), remédiation (5), runbook (5).
