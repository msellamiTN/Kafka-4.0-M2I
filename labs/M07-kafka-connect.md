# M07 — Intégration avec Kafka Connect

**Durée :** 3 h — **Mission :** connecter une source et une cible sans écrire de boucle de polling dédiée.

## TP guidé
- Démarrer le profil intégration.
- Interroger `http://localhost:8083/` et `/connector-plugins`.
- Identifier worker, connector, task et topics internes config/offset/status.
- Configurer un connecteur source si le plugin est présent.
- Configurer un connecteur sink compatible.
- Comparer modes standalone et distributed.

## Précaution
L'image Debezium Connect est une distribution de worker avec un ensemble défini de plugins. Vérifier les plugins installés et leurs compatibilités avant de démarrer l'exercice.

## Défi
Décrire un pipeline source → Kafka → sink, sa reprise, ses offsets et le risque de doublons.
