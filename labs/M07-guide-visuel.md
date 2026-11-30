# M07 — Intégration avec Kafka Connect

![Architecture Connect](../assets/diagrams/connect-architecture.svg)

## Mission
Connecter une source ou cible par configuration, observer worker, connector, task, converter, SMT, offsets et erreurs.

## 1. Démarrer et inventorier
```bash
docker compose --profile integration up -d
docker compose ps
curl -sS http://localhost:8083/ | python -m json.tool
curl -sS http://localhost:8083/connector-plugins | python -m json.tool
```
La présence du worker ne garantit pas un plugin source/sink donné. Choisissez uniquement un plugin retourné par `/connector-plugins`. Vérifiez documentation, version, paramètres, dépendances et licence.

## 2. Concepts
- Worker : héberge les connecteurs.
- Connector : logique d'intégration.
- Task : unité de travail parallélisable.
- Converter : sérialisation/désérialisation clés/valeurs.
- SMT : transformation légère.
- Topics internes config/offset/status : coordination et reprise du mode distributed.

## 3. Cycle REST
```bash
curl -sS http://localhost:8083/connectors | python -m json.tool
curl -i http://localhost:8083/connectors/<nom>/status
``
Créer via POST /connectors avec JSON `name` et `config`. Après chaque changement, vérifier status et logs. Ne commitez aucun secret en clair.

## 4. Modes
Standalone : état local au processus. Distributed : configuration, offsets et statuts dans Kafka, tâches réparties entre workers. Un seul worker distributed n'est pas une architecture HA.

## 5. Défi
Concevez source→Kafka→sink. Livrez plugins réellement disponibles, converters, reprise, offsets, erreurs et risque de doublons. Si aucun plugin adapté n'est présent, livrez un rapport de prérequis, pas une fausse preuve d'exécution.

## Dépannage
| Symptôme | Vérification |
|---|---|
| API indisponible | Worker et port 8083 |
| Plugin absent | Image/version/répertoire plugins |
| Connector FAILED | status, logs, config, dépendances |
| Valeur illisible | Converter/format |
| Doublons | source/sink, offsets, idempotence |
| Worker ne démarre pas | bootstrap/topics internes/RF |

## Preuves
Inventaire plugins, status d'un connecteur exécuté, config expurgée, logs, note reprise/doublons.
