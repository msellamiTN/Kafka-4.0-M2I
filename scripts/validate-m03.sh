#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
for path in labs/M03-guide-visuel.md labs/M03-journal.md src/producers/orders_producer.py tests/test_m03_producer.py; do
  test -s "$path" || { echo "MANQUANT: $path"; exit 1; }
done
python3 -m py_compile src/producers/orders_producer.py tests/test_m03_producer.py
python3 -m pytest -q tests/test_m03_producer.py
bash -n scripts/validate-m03.sh
echo "VALIDATION STATIQUE M03 TERMINEE."
echo "Aucun test d'intégration broker n'est exécuté par ce script."
