#!/usr/bin/env bash
set -euo pipefail

echo "[M01] Vérification de l'environnement Docker Compose"
docker compose ps --status running

echo "[M01] Vérification de l'API Kafka"
docker compose exec -T kafka /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server kafka:29092 >/dev/null

echo "[M01] Vérification du topic retail.orders"
docker compose exec -T kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --describe --topic retail.orders

echo "[M01] Contrôle terminé. Cette validation vérifie disponibilité et métadonnées, pas la haute disponibilité."
