#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
for path in labs/M03-guide-visuel.md labs/M03-journal.md java/producer-basic/pom.xml java/producer-basic/src/main/java/com/data2ai/academy/producer/OrdersProducer.java; do
  test -s "$path" || { echo "MANQUANT: $path"; exit 1; }
done
command -v mvn >/dev/null 2>&1 || { echo "Maven est requis pour M03"; exit 2; }
(cd java/producer-basic && mvn -B test)
bash -n scripts/validate-m03.sh
echo "M03 : tests unitaires Java exécutés."
echo "Aucun test broker n'est exécuté par ce script."
