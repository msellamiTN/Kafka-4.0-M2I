#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
for path in labs/M04-guide-visuel.md labs/M04-journal.md java/consumer-basic/pom.xml java/consumer-basic/src/main/java/com/data2ai/academy/consumer/OrdersConsumer.java; do
  test -s "$path" || { echo "MANQUANT: $path"; exit 1; }
done
command -v mvn >/dev/null 2>&1 || { echo "Maven est requis pour M04"; exit 2; }
(cd java/consumer-basic && mvn -B test)
bash -n scripts/validate-m04.sh
echo "M04 : tests unitaires Java exécutés."
echo "Le rebalance et le rejeu nécessitent un test broker en intégration."
