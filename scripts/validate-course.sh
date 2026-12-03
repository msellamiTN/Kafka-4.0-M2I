#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

echo "[1/5] Fichiers structurants"
for path in README.md docker-compose.yml labs/M03-guide-visuel.md labs/M04-guide-visuel.md labs/M09-guide-visuel.md java/producer-basic/pom.xml java/consumer-basic/pom.xml java/schema-avro/pom.xml streams-java/pom.xml; do
  test -s "$path" || { echo "MANQUANT: $path"; exit 1; }
done

echo "[2/5] Syntaxe shell"
for script in scripts/*.sh; do bash -n "$script"; done

echo "[3/5] Configuration Compose"
if command -v docker >/dev/null 2>&1; then
  docker compose config -q
else
  echo "SKIP: Docker non disponible"
fi

echo "[4/5] Projets Java"
command -v mvn >/dev/null 2>&1 || { echo "Maven est requis pour la validation Java"; exit 2; }
(cd java/producer-basic && mvn -B test)
(cd java/consumer-basic && mvn -B test)
(cd java/schema-avro && mvn -B test)
(cd streams-java && mvn -B test)

echo "[5/5] Validation terminée"
echo "Les tests Maven ne prouvent pas l'intégration broker ; démarrer Kafka et exécuter les scénarios d'intégration séparément."
