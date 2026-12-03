# Archive historique — piste Python

Fichier initial du parcours multi-langage antérieur à la décision Java-first.

Il est conservé à titre d'historique et n'est pas utilisé par la piste pédagogique actuelle.

Source originale : `tests/test_m04_consumer.py` sur la branche main avant bascule.

~~~text
import json
from argparse import Namespace

from src.consumers.orders_consumer import build_config, consume_loop, process_event


def args(**overrides):
    values = dict(
        bootstrap="localhost:9092", topic="retail.orders",
        group_id="test-retail-group", client_id="test-consumer",
        offset_reset="earliest", max_poll_interval_ms=300000,
        poll_timeout=0.01, max_messages=2, pause_before_commit=0,
        commit_mode="message", stop_on_error=True,
    )
    values.update(overrides)
    return Namespace(**values)


def test_build_config_disables_automatic_commit_and_offset_store():
    config = build_config(args())
    assert config["enable.auto.commit"] is False
    assert config["enable.auto.offset.store"] is False
    assert config["group.id"] == "test-retail-group"


def test_process_event_rejects_missing_business_fields():
    try:
        process_event({"event_id": "e1"})
    except ValueError as exc:
        assert "order_id" in str(exc)
    else:
        raise AssertionError("Un événement incomplet doit être rejeté")


class FakeMessage:
    def __init__(self, payload, offset=0, partition=0):
        self.payload, self._offset, self._partition = payload, offset, partition
    def error(self): return None
    def value(self): return self.payload
    def topic(self): return "retail.orders"
    def offset(self): return self._offset
    def partition(self): return self._partition


class FakeConsumer:
    def __init__(self, messages):
        self.messages = iter(messages)
        self.committed = []
        self.closed = False
    def subscribe(self, topics): self.topics = topics
    def poll(self, timeout): return next(self.messages, None)
    def commit(self, message, asynchronous):
        self.committed.append((message.partition(), message.offset(), asynchronous))
        return []
    def close(self): self.closed = True


def event(event_id):
    return json.dumps({
        "event_id": event_id, "event_type": "OrderCreated",
        "order_id": "o-" + event_id, "customer_id": "c-1"
    }).encode()


def test_consume_commits_only_after_handler_succeeds():
    consumer = FakeConsumer([FakeMessage(event("e1"), 4), FakeMessage(event("e2"), 5)])
    seen = []
    result = consume_loop(args(), consumer, handler=lambda payload: seen.append(payload["event_id"]))
    assert seen == ["e1", "e2"]
    assert result["processed"] == 2
    assert result["commits"] == 2
    assert consumer.committed == [(0, 4, False), (0, 5, False)]
    assert consumer.closed


def test_manual_mode_does_not_commit():
    consumer = FakeConsumer([FakeMessage(event("e1"), 4)])
    result = consume_loop(args(max_messages=1, commit_mode="manual"), consumer)
    assert result["processed"] == 1
    assert result["commits"] == 0
    assert consumer.committed == []

~~~
