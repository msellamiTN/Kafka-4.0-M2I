# Archive historique — piste Python

Fichier initial du parcours multi-langage antérieur à la décision Java-first.

Il est conservé à titre d'historique et n'est pas utilisé par la piste pédagogique actuelle.

Source originale : `src/consumers/orders_consumer.py` sur la branche main avant bascule.

~~~text
#!/usr/bin/env python3
"""Consommateur Retail : traitement avant commit, pour expérimenter le rejeu."""
from __future__ import annotations

import argparse
import json
import os
import time
from collections import Counter
from typing import Callable

from confluent_kafka import Consumer, KafkaException


def process_event(event: dict) -> None:
    """Traitement pédagogique : validation minimale et affichage."""
    required = ("event_id", "event_type", "order_id", "customer_id")
    missing = [field for field in required if not event.get(field)]
    if missing:
        raise ValueError(f"Événement invalide, champs absents : {missing}")
    print(
        f"TRAITÉ event_id={event['event_id']} order_id={event['order_id']} "
        f"customer_id={event['customer_id']}",
        flush=True,
    )


def build_config(args) -> dict:
    return {
        "bootstrap.servers": args.bootstrap,
        "group.id": args.group_id,
        "client.id": args.client_id,
        "auto.offset.reset": args.offset_reset,
        "enable.auto.commit": False,
        "enable.auto.offset.store": False,
        "max.poll.interval.ms": args.max_poll_interval_ms,
    }


def consume_loop(args, consumer, handler: Callable[[dict], None] = process_event) -> dict:
    counts = Counter()
    consumer.subscribe([args.topic])
    try:
        while args.max_messages == 0 or counts["processed"] < args.max_messages:
            msg = consumer.poll(args.poll_timeout)
            if msg is None:
                continue
            if msg.error():
                raise KafkaException(msg.error())

            try:
                event = json.loads(msg.value().decode("utf-8"))
                handler(event)
            except (UnicodeDecodeError, json.JSONDecodeError, ValueError) as exc:
                counts["processing_errors"] += 1
                print(
                    f"ERREUR_TRAITEMENT topic={msg.topic()} partition={msg.partition()} "
                    f"offset={msg.offset()} erreur={exc}",
                    flush=True,
                )
                # Ne pas avancer silencieusement l’offset : arrêt sur erreur.
                # Une reprise contrôlée nécessite retry borné / DLQ / quarantaine.
                raise

            counts["processed"] += 1
            counts[f"partition_{msg.partition()}"] += 1

            if args.pause_before_commit > 0:
                print(
                    f"PAUSE_AVANT_COMMIT {args.pause_before_commit}s "
                    f"partition={msg.partition()} offset={msg.offset()}",
                    flush=True,
                )
                time.sleep(args.pause_before_commit)

            if args.commit_mode == "message":
                committed = consumer.commit(message=msg, asynchronous=False)
                errors = [tp.error for tp in (committed or []) if tp.error is not None]
                if errors:
                    counts["commit_errors"] += len(errors)
                    raise RuntimeError(f"Échec du commit : {errors}")
                counts["commits"] += 1
            # manual : aucun commit explicite ; utile pour observer le rejeu au redémarrage.

    except KeyboardInterrupt:
        print("INTERRUPTION : arrêt demandé par l'apprenant.", flush=True)
    finally:
        consumer.close()

    result = {
        "group_id": args.group_id,
        "topic": args.topic,
        "processed": counts["processed"],
        "commits": counts["commits"],
        "processing_errors": counts["processing_errors"],
        "commit_errors": counts["commit_errors"],
        "partition_distribution": {
            key.removeprefix("partition_"): value
            for key, value in counts.items()
            if key.startswith("partition_")
        },
        "commit_mode": args.commit_mode,
    }
    print(json.dumps(result, indent=2, ensure_ascii=False), flush=True)
    return result


def parse_args():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--bootstrap", default=os.getenv("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092"))
    parser.add_argument("--topic", default="retail.orders")
    parser.add_argument("--group-id", default="retail-orders-analytics-v1")
    parser.add_argument("--client-id", default="data2ai-m04-orders-consumer")
    parser.add_argument("--offset-reset", choices=("earliest", "latest", "error"), default="earliest")
    parser.add_argument("--commit-mode", choices=("message", "manual"), default="message")
    parser.add_argument("--max-messages", type=int, default=0, help="0 = boucle continue")
    parser.add_argument("--poll-timeout", type=float, default=1.0)
    parser.add_argument("--pause-before-commit", type=float, default=0)
    parser.add_argument("--max-poll-interval-ms", type=int, default=300000)
    args = parser.parse_args()
    if args.max_messages < 0 or args.poll_timeout <= 0 or args.pause_before_commit < 0 or args.max_poll_interval_ms <= 0:
        parser.error("Paramètres numériques hors limites")
    if args.pause_before_commit * 1000 >= args.max_poll_interval_ms:
        parser.error("La pause avant commit doit rester inférieure à max.poll.interval.ms")
    return args


def main():
    args = parse_args()
    consumer = Consumer(build_config(args))
    consume_loop(args, consumer)


if __name__ == "__main__":
    main()

~~~
