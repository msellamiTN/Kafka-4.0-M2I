#!/usr/bin/env bash
set -euo pipefail
COMPOSE=(docker compose -f labs/m02/docker-compose.yml)

echo "[M02] Vérifier les trois nœuds"
"${COMPOSE[@]}" ps

echo "[M02] Vérifier le quorum KRaft"
docker exec m02-kafka-1 /opt/kafka/bin/kafka-metadata-quorum.sh --bootstrap-server kafka-1:9092 describe --status

echo "[M02] Vérifier les brokers et le topic de réplication"
docker exec m02-kafka-1 /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server kafka-1:9092 >/dev/null
docker exec m02-kafka-1 /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka-1:9092 --describe --topic m02.replication.lab

echo "[M02] Contrôles terminés. Vérifiez visuellement RF, leader, replicas et ISR."
