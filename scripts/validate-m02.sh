#!/usr/bin/env bash
set -euo pipefail

COMPOSE=(docker compose -f labs/m02/docker-compose.yml)
BROKERS=(m02-kafka-1 m02-kafka-2 m02-kafka-3)

echo "[M02] 1/4 — Vérifier les trois conteneurs"
"${COMPOSE[@]}" ps
for broker in "${BROKERS[@]}"; do
  state="$(docker inspect --format '{{.State.Running}}' "$broker" 2>/dev/null || true)"
  if [[ "$state" != "true" ]]; then
    echo "ERREUR: $broker n'est pas démarré (state=$state)." >&2
    exit 1
  fi
done

echo "[M02] 2/4 — Vérifier l'API de chaque broker depuis le réseau Docker"
for broker in kafka-1 kafka-2 kafka-3; do
  echo "  -> $broker"
  docker exec m02-kafka-1 /opt/kafka/bin/kafka-broker-api-versions.sh \
    --bootstrap-server "$broker:9092" >/dev/null
done

echo "[M02] 3/4 — Vérifier le quorum KRaft"
docker exec m02-kafka-1 /opt/kafka/bin/kafka-metadata-quorum.sh \
  --bootstrap-server kafka-1:9092 describe --status

echo "[M02] 4/4 — Vérifier le topic RF=3"
description="$(docker exec m02-kafka-1 /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka-1:9092 --describe --topic m02.replication.lab)"
printf '%s\n' "$description"
if ! grep -q 'ReplicationFactor: 3' <<<"$description"; then
  echo "ERREUR: le topic m02.replication.lab n'affiche pas RF=3." >&2
  exit 1
fi

echo "[M02] Contrôles techniques réussis."
echo "[M02] Vérifiez aussi visuellement le leader et l'ISR de chaque partition."
echo "[M02] Ce script ne démontre pas une disponibilité de production."
