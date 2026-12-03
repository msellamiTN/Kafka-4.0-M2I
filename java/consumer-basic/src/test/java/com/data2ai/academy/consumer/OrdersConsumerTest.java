package com.data2ai.academy.consumer;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Duration;
import java.util.List;
import java.util.Properties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.MockConsumer;
import org.apache.kafka.clients.consumer.OffsetResetStrategy;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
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
    @Test void disablesAutoCommit() {
        Properties properties = OrdersConsumer.defaultProperties("localhost:9092", "group", "client");
        assertEquals("false", properties.getProperty(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG));
    }
    @Test void mockConsumerReceivesAndCommitsOnlyProcessedOffset() throws Exception {
        MockConsumer<String, String> mock = new MockConsumer<>(OffsetResetStrategy.EARLIEST);
        TopicPartition tp = new TopicPartition("retail.orders", 0);
        mock.assign(List.of(tp));
        mock.updateBeginningOffsets(java.util.Map.of(tp, 0L));
        mock.addRecord(new ConsumerRecord<>("retail.orders", 0, 7L, "ORD-1", VALID));
        var records = mock.poll(Duration.ZERO);
        assertEquals(1, OrdersConsumer.processBatch(mock, records));
        assertEquals(8L, mock.committed(java.util.Set.of(tp)).get(tp).offset());
        mock.close();
    }
}
