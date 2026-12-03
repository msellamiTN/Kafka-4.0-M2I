package com.data2ai.academy.producer;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class OrderCreatedTest {
    @Test void createsValidOrderEvent() {
        var event = OrderCreated.create("ORD-1", "CUST-1", 1299, "EUR");
        assertEquals("OrderCreated", event.eventType());
        assertEquals(1299, event.amountMinor());
        assertNotNull(event.eventId());
        assertNotNull(event.eventTime());
    }
    @Test void rejectsNegativeAmount() {
        assertThrows(IllegalArgumentException.class,
            () -> OrderCreated.create("ORD-1", "CUST-1", -1, "EUR"));
    }
    @Test void rejectsMissingCustomer() {
        assertThrows(IllegalArgumentException.class,
            () -> OrderCreated.create("ORD-1", " ", 100, "EUR"));
    }
}