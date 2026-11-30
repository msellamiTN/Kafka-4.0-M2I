#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

echo "[1/6] Vérification des fichiers structurants"
for path in README.md docker-compose.yml requirements.txt labs/M00-guide-visuel.md labs/M03-guide-visuel.md labs/M09-guide-visuel.md streams-java/pom.xml; do
  test -s "$path" || { echo "MANQUANT: $path"; exit 1; }
done

echo "[2/6] Syntaxe des scripts shell"
for script in scripts/*.sh; do bash -n "$script"; done

echo "[3/6] Validation de la configuration Docker Compose"
docker compose config -q

echo "[4/6] Compilation syntaxique Python"
python3 -m compileall -q src

echo "[5/6] Validation JSON des notebooks"
python3 - <<'PY'
import json
from pathlib import Path
for path in sorted(Path("notebooks").glob("*.ipynb")):
    with path.open(encoding="utf-8") as stream:
        notebook = json.load(stream)
    assert notebook.get("nbformat", 0) >= 4, f"nbformat invalide: {path}"
    print(f"OK {path}")
PY

echo "[6/6] Build Maven (si Maven est installé)"
if command -v mvn >/dev/null 2>&1; then
  (cd streams-java && mvn -q -DskipTests package)
else
  echo "SKIP: Maven absent ; installer Java 21+ et Maven pour valider M06."
fi

echo "VALIDATION STATIQUE TERMINEE."
echo "Cette commande ne remplace pas les tests d'intégration Kafka/Schema Registry/Connect."
