#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
for path in labs/M05-guide-visuel.md java/schema-avro/pom.xml java/schema-avro/src/main/java/com/data2ai/academy/avro/AvroOrdersProducer.java java/schema-avro/src/main/java/com/data2ai/academy/avro/AvroOrdersConsumer.java java/schema-avro/src/test/java/com/data2ai/academy/avro/AvroSchemaResolutionTest.java; do
  test -s "$path" || { echo "MANQUANT: $path"; exit 1; }
done
command -v mvn >/dev/null 2>&1 || { echo "Maven est requis pour M05"; exit 2; }
(cd java/schema-avro && mvn -B test)
bash -n scripts/validate-m05.sh
echo "M05 : tests unitaires Avro exécutés."
echo "L'intégration Kafka/Apicurio doit être testée séparément avec le profil integration."
