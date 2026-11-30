package com.data2ai.academy;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.apache.kafka.streams.kstream.Windowed;
import org.apache.kafka.streams.processor.TimestampExtractor;
import org.apache.kafka.streams.KeyValue;

public final class OrdersAggregation {
    private static final Pattern CUSTOMER = Pattern.compile("\"customer_id\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern AMOUNT = Pattern.compile("\"amount\"\\s*:\\s*([0-9]+(?:\\.[0-9]{1,2})?)");
    private static final Pattern EVENT_TIME = Pattern.compile("\"event_time\"\\s*:\\s*\"([^\"]+)\"");

    private OrdersAggregation() {}

    private static String field(Pattern pattern, String json) {
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) throw new IllegalArgumentException("Champ obligatoire absent: " + pattern);
        return matcher.group(1);
    }

    private static long amountInCents(String json) {
        return new BigDecimal(field(AMOUNT, json)).movePointRight(2).longValueExact();
    }

    public static final class OrderTimestampExtractor implements TimestampExtractor {
        @Override
        public long extract(ConsumerRecord<Object, Object> record, long partitionTime) {
            try {
                return Instant.parse(field(EVENT_TIME, String.valueOf(record.value()))).toEpochMilli();
            } catch (RuntimeException ex) {
                throw new IllegalArgumentException("event_time ISO-8601 requis pour event-time", ex);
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

        KStream<String, Long> customerAmounts = orders.map((key, json) -> {
            String customerId = field(CUSTOMER, json);
            long cents = amountInCents(json);
            return KeyValue.pair(customerId, cents);
        });

        var totals = customerAmounts
            .groupByKey(Grouped.with(Serdes.String(), Serdes.Long()))
            .windowedBy(TimeWindows.ofSizeAndGrace(Duration.ofMinutes(5), Duration.ofMinutes(1)))
            .aggregate(
                () -> 0L,
                (customer, cents, total) -> Math.addExact(total, cents),
                Materialized.with(Serdes.String(), Serdes.Long())
            );

        totals.toStream()
            .map((Windowed<String> windowed, Long cents) ->
                KeyValue.pair(
                    windowed.key() + "|" + windowed.window().start(),
                    Long.toString(cents)
                )
            )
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
        config.put(StreamsConfig.STATE_DIR_CONFIG, System.getenv().getOrDefault("KAFKA_STREAMS_STATE_DIR", "/tmp/kafka-streams"));

        KafkaStreams streams = new KafkaStreams(buildTopology(), config);
        Runtime.getRuntime().addShutdownHook(new Thread(streams::close));
        streams.start();
    }
}
