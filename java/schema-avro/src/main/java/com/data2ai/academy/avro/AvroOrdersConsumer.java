package com.data2ai.academy.avro;

import io.apicurio.registry.serde.avro.AvroKafkaDeserializer;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;

public final class AvroOrdersConsumer {
    private AvroOrdersConsumer() {}

    public static void main(String[] args) {
        String bootstrap = System.getenv().getOrDefault("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092");
        String registry = System.getenv().getOrDefault("SCHEMA_REGISTRY_URL",
            "http://localhost:8081/apis/registry/v3");
        String topic = System.getenv().getOrDefault("KAFKA_TOPIC", "retail.orders-avro");
        String group = System.getenv().getOrDefault("KAFKA_GROUP_ID", "retail-avro-consumer-v1");
        int limit = args.length > 0 ? Integer.parseInt(args[0]) : 0;
        int processed = 0;

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, group);
        props.put(ConsumerConfig.CLIENT_ID_CONFIG, "retail-avro-orders-consumer");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, AvroKafkaDeserializer.class.getName());
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put("apicurio.registry.url", registry);

        try (KafkaConsumer<String, GenericRecord> consumer = new KafkaConsumer<>(props)) {
            consumer.subscribe(List.of(topic));
            while (limit == 0 || processed < limit) {
                var records = consumer.poll(Duration.ofMillis(500));
                for (ConsumerRecord<String, GenericRecord> record : records) {
                    GenericRecord value = record.value();
                    System.out.printf("AVRO_READ event_id=%s order_id=%s customer_id=%s amount_minor=%s%n",
                        value.get("event_id"), value.get("order_id"), value.get("customer_id"),
                        value.get("amount_minor"));
                    TopicPartition partition = new TopicPartition(record.topic(), record.partition());
                    consumer.commitSync(Map.of(partition, new OffsetAndMetadata(record.offset() + 1)));
                    processed++;
                    if (limit > 0 && processed >= limit) break;
                }
            }
        }
    }
}
