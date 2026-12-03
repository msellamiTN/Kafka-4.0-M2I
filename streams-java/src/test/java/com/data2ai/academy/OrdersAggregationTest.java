package com.data2ai.academy;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.util.Properties;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.TopologyTestDriver;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.TestInputTopic;
import org.apache.kafka.streams.TestOutputTopic;
import org.junit.jupiter.api.Test;

class OrdersAggregationTest {
    private static final String VALID = """
      {"event_id":"e1","event_type":"OrderCreated","order_id":"o1",
       "customer_id":"c1","amount_minor":1250,"currency":"EUR",
       "event_time":"2026-12-03T10:00:00Z","schema_version":1}
      """;

    @Test
    void aggregatesMinorUnitsByCustomerAndWindow() {
        Properties props = new Properties();
        props.put(StreamsConfig.APPLICATION_ID_CONFIG, "test-retail-streams");
        props.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "dummy:9092");
        props.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass());
        props.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.String().getClass());
        try (TopologyTestDriver driver = new TopologyTestDriver(OrdersAggregation.buildTopology(), props)) {
            TestInputTopic<String, String> input = driver.createInputTopic(
                "retail.orders", Serdes.String().serializer(), Serdes.String().serializer());
            TestOutputTopic<String, String> output = driver.createOutputTopic(
                "retail.customer-sales-5m", Serdes.String().deserializer(), Serdes.String().deserializer());
            input.pipeInput("o1", VALID, Instant.parse("2026-12-03T10:00:00Z"));
            input.pipeInput("o2", VALID.replace("\"e1\"", "\"e2\"").replace("\"o1\"", "\"o2\"")
                .replace("1250", "2750"), Instant.parse("2026-12-03T10:01:00Z"));
            var values = output.readKeyValuesToMap();
            assertEquals("4000", values.get("c1|1796292000000"));
        }
    }

    @Test
    void rejectsInvalidMinorAmount() {
        assertThrows(IllegalArgumentException.class,
            () -> OrdersAggregation.amountMinor(VALID.replace("1250", "-1")));
    }

    @Test
    void requiresCustomerId() {
        assertThrows(IllegalArgumentException.class,
            () -> OrdersAggregation.customerId(VALID.replace("\"customer_id\":\"c1\",", "")));
    }
}
