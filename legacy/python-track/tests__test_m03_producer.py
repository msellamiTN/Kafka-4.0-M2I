# Archive historique — piste Python

Fichier initial du parcours multi-langage antérieur à la décision Java-first.

Il est conservé à titre d'historique et n'est pas utilisé par la piste pédagogique actuelle.

Source originale : `tests/test_m03_producer.py` sur la branche main avant bascule.

~~~text
from argparse import Namespace
import pytest
from src.producers.orders_producer import build_config, build_event, run_production

def args(**overrides):
    values = dict(bootstrap="localhost:9092", topic="retail.orders", count=5,
        customer_count=2, key_field="order_id", acks="all", idempotence=True,
        compression="lz4", linger_ms=20, batch_size=32768, flush_timeout=5)
    values.update(overrides)
    return Namespace(**values)

def test_build_event_has_required_fields_and_valid_customer():
    event = build_event(3, customer_count=2)
    assert {"event_id", "event_type", "order_id", "customer_id", "amount", "currency", "event_time"} <= event.keys()
    assert event["event_type"] == "OrderCreated"
    assert event["customer_id"] == "CUST-00001"

def test_build_event_rejects_zero_customers():
    with pytest.raises(ValueError):
        build_event(0, customer_count=0)

def test_idempotence_requires_acks_all():
    with pytest.raises(ValueError, match="acks=all"):
        build_config(args(acks="1", idempotence=True))

def test_build_config_exposes_experiment_parameters():
    config = build_config(args(linger_ms=7, compression="zstd"))
    assert config["acks"] == "all" and config["enable.idempotence"] is True
    assert config["linger.ms"] == 7 and config["compression.type"] == "zstd"

class FakeMessage:
    def partition(self): return 1

class FakeProducer:
    def __init__(self): self.sent = []
    def produce(self, topic, key, value, callback):
        self.sent.append((topic, key, value)); callback(None, FakeMessage())
    def poll(self, timeout): return 0
    def flush(self, timeout): return 0

def test_run_production_counts_callbacks_and_flushes():
    fake = FakeProducer()
    result = run_production(args(count=4), fake)
    assert len(fake.sent) == 4
    assert result["submitted"] == result["callbacks_ok"] == 4
    assert result["errors"] == result["remaining_after_flush"] == 0
    assert result["partition_distribution"] == {"1": 4}

~~~
