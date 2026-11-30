#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
for path in labs/M04-guide-visuel.md labs/M04-journal.md src/consumers/orders_consumer.py tests/test_m04_consumer.py; do
  test -s "$path" || { echo "MANQUANT: $path"; exit 1; }
done
python3 -m py_compile src/consumers/orders_consumer.py tests/test_m04_consumer.py
python3 -m pytest -q tests/test_m04_consumer.py
bash -n scripts/validate-m04.sh
echo "VALIDATION STATIQUE M04 TERMINEE."
echo "Les rebalances et rejeux nécessitent un test d'intégration avec Kafka."
