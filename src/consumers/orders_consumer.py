import json
import os
from confluent_kafka import Consumer, KafkaException

consumer = Consumer({
    'bootstrap.servers': os.getenv('KAFKA_BOOTSTRAP_SERVERS', 'localhost:9092'),
    'group.id': 'retail-orders-analytics-v1',
    'auto.offset.reset': 'earliest',
    'enable.auto.commit': False,
})
consumer.subscribe(['retail.orders'])
try:
    while True:
        msg = consumer.poll(1.0)
        if msg is None:
            continue
        if msg.error():
            raise KafkaException(msg.error())
        event = json.loads(msg.value().decode())
        print(event)
        # Commit seulement après le traitement métier réussi.
        consumer.commit(message=msg, asynchronous=False)
except KeyboardInterrupt:
    print('Arrêt du consommateur')
finally:
    consumer.close()
