package com.data2ai.academy.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.List;
import java.util.Properties;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;

public final class OrdersConsumer {
    private static final ObjectMapper JSON = new ObjectMapper();
    private OrdersConsumer() {}

    static JsonNode validate(String payload) throws Exception {
        JsonNode node = JSON.readTree(payload);
        for (String field : List.of("event_id", "event_type", "order_id", "customer_id", "event_time")) {
            if (!node.hasNonNull(field) || node.get(field).asText().isBlank()) {
                throw new IllegalArgumentException("Missing required field: " + field);
            }
        }
        if (!node.hasNonNull("amount_minor") || !node.get("amount_minor").canConvertToLong()
                || node.get("amount_minor").longValue() < 0) {
            throw new IllegalArgumentException("amount_minor must be a non-negative integer");
        }
        return node;
    }

    public static Properties defaultProperties(String bootstrap, String groupId, String clientId) {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.CLIENT_ID_CONFIG, clientId);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 100);
        return props;
    }

    public static void main(String[] args) {
        String bootstrap = System.getenv().getOrDefault("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092");
        String topic = System.getenv().getOrDefault("KAFKA_TOPIC", "retail.orders");
        String groupId = System.getenv().getOrDefault("KAFKA_GROUP_ID", "retail-orders-consumer-v1");
        long maxMessages = args.length > 0 ? Long.parseLong(args[0]) : 0;
        long processed = 0;

        try (KafkaConsumer<String, String> consumer =
                 new KafkaConsumer<>(defaultProperties(bootstrap, groupId, "orders-consumer"))) {
            consumer.subscribe(List.of(topic));
            while (maxMessages == 0 || processed < maxMessages) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));
                for (ConsumerRecord<String, String> record : records) {
                    try {
                        JsonNode event = validate(record.value());
                        // Production work is intentionally replaced by a visible lab action.
                        System.out.printf("PROCESSED eventId=%s orderId=%s partition=%d offset=%d%n",
                            event.get("event_id").asText(), event.get("order_id").asText(),
                            record.partition(), record.offset());
                        processed++;
                    } catch (Exception processingFailure) {
                        System.err.printf("PROCESSING_FAILED partition=%d offset=%d reason=%s%n",
                            record.partition(), record.offset(), processingFailure.getMessage());
                        // Stop without committing this record; a controlled retry/DLQ is a later exercise.
                        throw new IllegalStateException("Processing failed; offset not committed", processingFailure);
                    }
                }
                if (!records.isEmpty()) consumer.commitSync();
            }
        }
    }
}