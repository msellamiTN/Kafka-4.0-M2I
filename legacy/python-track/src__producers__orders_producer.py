# Archive historique — piste Python

Fichier initial du parcours multi-langage antérieur à la décision Java-first.

Il est conservé à titre d'historique et n'est pas utilisé par la piste pédagogique actuelle.

Source originale : `src/producers/orders_producer.py` sur la branche main avant bascule.

~~~text
#!/usr/bin/env python3
"""Producteur pédagogique Retail pour Kafka 4.0."""
from __future__ import annotations
import argparse, json, os, time
from collections import Counter
from datetime import datetime, timezone
from uuid import uuid4
from confluent_kafka import Producer

def build_event(index: int, customer_count: int = 100) -> dict:
    if customer_count < 1: raise ValueError('customer_count doit être >= 1')
    return {'event_id': str(uuid4()), 'event_type': 'OrderCreated', 'order_id': str(uuid4()),
            'customer_id': f'CUST-{index % customer_count:05d}',
            'amount': round(20 + (index % 100) * 3.75, 2), 'currency': 'EUR',
            'event_time': datetime.now(timezone.utc).isoformat()}

def build_config(args):
    if args.idempotence and args.acks != 'all': raise ValueError('L’idempotence exige acks=all dans ce laboratoire.')
    return {'bootstrap.servers': args.bootstrap, 'client.id': 'data2ai-m03-orders-producer',
            'acks': args.acks, 'enable.idempotence': args.idempotence,
            'compression.type': args.compression, 'linger.ms': args.linger_ms,
            'batch.size': args.batch_size, 'message.timeout.ms': 120000}

def run_production(args, producer):
    counts = Counter(); started = time.perf_counter()
    def delivery_report(err, msg):
        if err is not None: counts['errors'] += 1
        else: counts['callbacks_ok'] += 1; counts[f'partition_{msg.partition()}'] += 1
    for index in range(args.count):
        event = build_event(index, args.customer_count)
        key = event[args.key_field].encode('utf-8')
        value = json.dumps(event, separators=(',', ':'), ensure_ascii=False).encode('utf-8')
        while True:
            try:
                producer.produce(args.topic, key=key, value=value, callback=delivery_report)
                counts['submitted'] += 1; break
            except BufferError:
                counts['queue_full_events'] += 1; producer.poll(0.1)
        producer.poll(0)
    remaining = producer.flush(args.flush_timeout); elapsed = time.perf_counter() - started
    submitted, ok = counts['submitted'], counts['callbacks_ok']
    result = {'topic': args.topic, 'count_requested': args.count, 'submitted': submitted,
              'callbacks_ok': ok, 'errors': counts['errors'], 'remaining_after_flush': remaining,
              'queue_full_events': counts['queue_full_events'], 'elapsed_seconds': round(elapsed, 3),
              'events_per_second_submitted': round(submitted / elapsed, 2) if elapsed else 0,
              'acks': args.acks, 'idempotence': args.idempotence, 'compression': args.compression,
              'linger_ms': args.linger_ms, 'batch_size': args.batch_size, 'key_field': args.key_field,
              'partition_distribution': {k.removeprefix('partition_'): v for k, v in counts.items() if k.startswith('partition_')},
              'delivery_semantics_note': 'acks=0 : aucun accusé broker.' if args.acks == '0' else 'Callbacks selon la configuration acks choisie.'}
    print(json.dumps(result, indent=2, ensure_ascii=False))
    if remaining or counts['errors'] or ok != submitted:
        raise RuntimeError(f'Livraison incomplète : submitted={submitted}, callbacks_ok={ok}, errors={counts["errors"]}, remaining={remaining}')
    return result

def parse_args():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--bootstrap', default=os.getenv('KAFKA_BOOTSTRAP_SERVERS', 'localhost:9092'))
    p.add_argument('--topic', default='retail.orders'); p.add_argument('--count', type=int, default=10)
    p.add_argument('--customer-count', type=int, default=100)
    p.add_argument('--key-field', choices=('order_id', 'customer_id'), default='order_id')
    p.add_argument('--acks', choices=('0', '1', 'all'), default='all')
    p.add_argument('--idempotence', action=argparse.BooleanOptionalAction, default=True)
    p.add_argument('--compression', choices=('none', 'gzip', 'snappy', 'lz4', 'zstd'), default='lz4')
    p.add_argument('--linger-ms', type=int, default=20); p.add_argument('--batch-size', type=int, default=32768)
    p.add_argument('--flush-timeout', type=float, default=30)
    a = p.parse_args()
    if a.count < 1 or a.customer_count < 1 or a.linger_ms < 0 or a.batch_size < 1 or a.flush_timeout <= 0: p.error('Paramètres numériques hors limites')
    try: build_config(a)
    except ValueError as exc: p.error(str(exc))
    return a

def main():
    args = parse_args(); run_production(args, Producer(build_config(args)))

if __name__ == '__main__': main()
~~~
