package com.data2ai.academy.producer;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Duration;
import java.util.List;
import java.util.Properties;
import org.apache.kafka.clients.producer.MockProducer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;

class OrdersProducerTest {
    @Test void sendsOrderIdAsKeyAndSerializesEvent() throws Exception {
        MockProducer<String, String> mock = new MockProducer<>(true, new StringSerializer(), new StringSerializer());
        try (OrdersProducer producer = new OrdersProducer(mock, "retail.orders")) {
            OrderCreated event = OrderCreated.create("ORD-42", "CUST-2", 2599, "EUR");
            producer.send(event);
            producer.flush(Duration.ofSeconds(1));
            assertEquals(1, mock.history().size());
            var record = mock.history().getFirst();
            assertEquals("retail.orders", record.topic());
            assertEquals("ORD-42", record.key());
            assertTrue(record.value().contains("\"amountMinor\":2599"));
            assertEquals(1, producer.deliveredCount());
            assertEquals(0, producer.failedCount());
        }
    }

    @Test void defaultPropertiesEnableIdempotenceAndAllAcks() {
        Properties props = OrdersProducer.defaultProperties("localhost:9092", "test");
        assertEquals("all", props.getProperty("acks"));
        assertEquals("true", props.getProperty("enable.idempotence"));
    }
}
