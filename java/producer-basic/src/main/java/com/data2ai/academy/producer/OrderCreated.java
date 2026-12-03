package com.data2ai.academy.producer;

import java.time.Instant;
import java.util.UUID;

public record OrderCreated(
    String eventId,
    String eventType,
    String orderId,
    String customerId,
    long amountMinor,
    String currency,
    Instant eventTime,
    int schemaVersion
) {
    public static OrderCreated create(String orderId, String customerId, long amountMinor, String currency) {
        if (orderId == null || orderId.isBlank()) throw new IllegalArgumentException("orderId is required");
        if (customerId == null || customerId.isBlank()) throw new IllegalArgumentException("customerId is required");
        if (amountMinor < 0) throw new IllegalArgumentException("amountMinor must be >= 0");
        if (currency == null || !currency.matches("[A-Z]{3}")) throw new IllegalArgumentException("currency must be ISO-like 3-letter code");
        return new OrderCreated(UUID.randomUUID().toString(), "OrderCreated", orderId, customerId,
            amountMinor, currency, Instant.now(), 1);
    }
}