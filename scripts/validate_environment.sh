#!/usr/bin/env bash
set -euo pipefail

echo '== Docker =='
docker version --format '{{.Server.Version}}'
echo '== Compose =='
docker compose version
echo '== Services =='
docker compose ps
echo '== Kafka API versions =='
docker exec kafka /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server kafka:29092
echo '== Topics =='
docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --list
echo 'Environnement validé.'
