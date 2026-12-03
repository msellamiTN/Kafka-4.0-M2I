package com.data2ai.academy;

import java.time.Duration;
import java.util.Properties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.apache.kafka.streams.kstream.Windowed;
import org.apache.kafka.streams.processor.TimestampExtractor;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Retail aggregate by customer and 5-minute event-time window.
 * Monetary values are represented in minor units (for EUR, cents).
 */
public final class OrdersAggregation {
    private static final ObjectMapper JSON = new ObjectMapper();
    private OrdersAggregation() {}

    static JsonNode parse(String json) {
        try {
            return JSON.readTree(json);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid OrderCreated JSON", ex);
        }
    }

    static long amountMinor(String json) {
        JsonNode node = parse(json);
        if (!node.hasNonNull("amount_minor") || !node.get("amount_minor").canConvertToLong()) {
            throw new IllegalArgumentException("amount_minor must be an integer");
        }
        long amount = node.get("amount_minor").longValue();
        if (amount < 0) throw new IllegalArgumentException("amount_minor must be >= 0");
        return amount;
    }

    static String customerId(String json) {
        JsonNode node = parse(json);
        if (!node.hasNonNull("customer_id") || !node.get("customer_id").isTextual()
                || node.get("customer_id").asText().isBlank()) {
            throw new IllegalArgumentException("customer_id is required");
        }
        return node.get("customer_id").asText();
    }

    public static final class OrderTimestampExtractor implements TimestampExtractor {
        @Override
        public long extract(ConsumerRecord<Object, Object> record, long partitionTime) {
            try {
                JsonNode node = parse(String.valueOf(record.value()));
                if (!node.hasNonNull("event_time")) throw new IllegalArgumentException("event_time is required");
                return java.time.Instant.parse(node.get("event_time").asText()).toEpochMilli();
            } catch (RuntimeException ex) {
                throw new IllegalArgumentException("event_time must be a UTC ISO-8601 instant", ex);
            }
        }
    }

    static Topology buildTopology() {
        StreamsBuilder builder = new StreamsBuilder();
        KStream<String, String> orders = builder.stream(
            "retail.orders",
            Consumed.with(Serdes.String(), Serdes.String())
                .withTimestampExtractor(new OrderTimestampExtractor())
        );
        KStream<String, Long> customerAmounts = orders.map((key, json) ->
            KeyValue.pair(customerId(json), amountMinor(json)));

        var totals = customerAmounts
            .groupByKey(Grouped.with(Serdes.String(), Serdes.Long()))
            .windowedBy(TimeWindows.ofSizeAndGrace(Duration.ofMinutes(5), Duration.ofMinutes(1)))
            .aggregate(
                () -> 0L,
                (customer, cents, total) -> Math.addExact(total, cents),
                Materialized.with(Serdes.String(), Serdes.Long())
            );

        totals.toStream()
            .map((Windowed<String> w, Long cents) -> KeyValue.pair(
                w.key() + "|" + w.window().start(), Long.toString(cents)))
            .to("retail.customer-sales-5m", Produced.with(Serdes.String(), Serdes.String()));
        return builder.build();
    }

    public static void main(String[] args) {
        Properties config = new Properties();
        config.put(StreamsConfig.APPLICATION_ID_CONFIG, "retail-customer-sales-5m-v1");
        config.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG,
            System.getenv().getOrDefault("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092"));
        config.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass().getName());
        config.put(StreamsConfig.DEFAULT_VALUE_SERDE_CLASS_CONFIG, Serdes.String().getClass().getName());
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        config.put(StreamsConfig.STATE_DIR_CONFIG,
            System.getenv().getOrDefault("KAFKA_STREAMS_STATE_DIR", "/tmp/kafka-streams"));
        KafkaStreams streams = new KafkaStreams(buildTopology(), config);
        Runtime.getRuntime().addShutdownHook(new Thread(streams::close));
        streams.start();
    }
}
