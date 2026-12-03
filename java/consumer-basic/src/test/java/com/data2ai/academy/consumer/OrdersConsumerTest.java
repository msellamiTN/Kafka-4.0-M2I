package com.data2ai.academy.consumer;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class OrdersConsumerTest {
    private static final String VALID = """
      {"event_id":"e1","event_type":"OrderCreated","order_id":"o1",
       "customer_id":"c1","amount_minor":1000,"currency":"EUR",
       "event_time":"2026-12-03T10:00:00Z","schema_version":1}
      """;
    @Test void validatesRequiredEvent() throws Exception {
        assertEquals("o1", OrdersConsumer.validate(VALID).get("order_id").asText());
    }
    @Test void rejectsMissingEventId() {
        assertThrows(Exception.class, () -> OrdersConsumer.validate(VALID.replace("\"event_id\":\"e1\",", "")));
    }
    @Test void rejectsNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> OrdersConsumer.validate(VALID.replace("1000", "-10")));
    }
}