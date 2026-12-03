# M07 — Kafka Connect : runtime, plugins et intégration

## Objectifs

Distinguer worker, connector, task, converter, SMT, DLQ, offsets et API REST ; inventorier les plugins réellement installés ; déployer et diagnostiquer une intégration.

## 1. Démarrer et inventorier

```bash
docker compose --profile integration up -d
docker compose ps
curl -sS http://localhost:8083/connector-plugins | python -m json.tool
```

La présence du worker ne garantit pas un plugin source/sink donné. Seul l'inventaire réel de cette image permet de choisir un TP. Un connecteur JDBC ne doit pas être annoncé si le plugin JDBC n'est pas présent.

## 2. Modèle mental

- Worker : processus JVM qui exécute Connect.
- Connector : configure et découpe le travail.
- Task : unité de traitement assignée à un worker.
- Converter : transforme bytes ↔ données structurées.
- SMT : transformation légère record par record.
- Config/offset/status topics : persistance de l'état du cluster distributed.

## 3. API REST

```bash
curl -sS http://localhost:8083/ | python -m json.tool
curl -sS http://localhost:8083/connectors | python -m json.tool
curl -sS http://localhost:8083/connector-plugins | python -m json.tool
```

Créer via POST /connectors avec un JSON `name` et `config`. Après chaque déploiement, vérifier `status` et logs. Ne jamais versionner un mot de passe réel en clair.

## 4. Extensions Java

Un connecteur custom implémente les interfaces Connect appropriées, fournit un découpage en tâches, une politique de configuration et des offsets source. Le JAR est installé dans `plugin.path` de tous les workers concernés, puis le runtime est redémarré.

## 5. Défi

Concevoir source → Kafka → sink. Produire un inventaire de plugins, configuration expurgée, status, stratégie de reprise et traitement des doublons. En absence du plugin cible, rendre un rapport de prérequis plutôt que simuler une preuve.

## Livrables

Inventaire REST, config versionnée sans secrets, état connector/task, logs, décision converter, analyse des offsets et reprise.
