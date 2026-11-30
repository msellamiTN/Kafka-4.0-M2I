import json
import os
from datetime import datetime, timezone
from uuid import uuid4
from confluent_kafka import Producer

BOOTSTRAP = os.getenv('KAFKA_BOOTSTRAP_SERVERS', 'localhost:9092')
TOPIC = 'retail.orders'

producer = Producer({
    'bootstrap.servers': BOOTSTRAP,
    'client.id': 'data2ai-orders-producer',
    'acks': 'all',
    'enable.idempotence': True,
    'compression.type': 'lz4',
    'linger.ms': 20,
    'batch.size': 32768,
})

def delivery_report(err, msg):
    if err:
        print(f'ECHEC LIVRAISON: {err}')
    else:
        print(f'Livré {msg.topic()} [{msg.partition()}] offset={msg.offset()}')

for i in range(10):
    order_id = str(uuid4())
    event = {
        'event_id': str(uuid4()),
        'event_type': 'OrderCreated',
        'order_id': order_id,
        'customer_id': f'CUST-{i % 4:03d}',
        'amount': round(20 + i * 3.75, 2),
        'currency': 'EUR',
        'event_time': datetime.now(timezone.utc).isoformat(),
    }
    producer.produce(TOPIC, key=order_id.encode(), value=json.dumps(event).encode(), callback=delivery_report)
    producer.poll(0)

remaining = producer.flush(10)
if remaining:
    raise RuntimeError(f'{remaining} message(s) encore en attente')
