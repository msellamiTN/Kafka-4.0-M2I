package com.data2ai.academy.avro;

import io.apicurio.registry.serde.avro.AvroKafkaSerializer;
import java.time.Instant;
import java.util.Properties;
import java.util.UUID;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

public final class AvroOrdersProducer {
    private AvroOrdersProducer() {}

    public static void main(String[] args) throws Exception {
        String bootstrap = System.getenv().getOrDefault("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092");
        String registry = System.getenv().getOrDefault("SCHEMA_REGISTRY_URL",
            "http://localhost:8081/apis/registry/v3");
        String topic = System.getenv().getOrDefault("KAFKA_TOPIC", "retail.orders-avro");
        int count = args.length > 0 ? Integer.parseInt(args[0]) : 5;

        Schema schema = OrderAvroSupport.loadSchema("/avro/order-v1.avsc");
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        props.put(ProducerConfig.CLIENT_ID_CONFIG, "retail-avro-orders-producer");
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, AvroKafkaSerializer.class.getName());
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        props.put("apicurio.registry.url", registry);
        props.put("apicurio.registry.auto-register", true);

        try (KafkaProducer<String, GenericRecord> producer = new KafkaProducer<>(props)) {
            for (int i = 1; i <= count; i++) {
                String orderId = "AVRO-ORD-" + i;
                GenericRecord value = OrderAvroSupport.orderV1(
                    schema, UUID.randomUUID().toString(), orderId,
                    "CUST-" + String.format("%04d", i % 20), 2500L + i * 125L,
                    Instant.now().toString());
                var metadata = producer.send(new ProducerRecord<>(topic, orderId, value)).get();
                System.out.printf("AVRO_DELIVERED topic=%s partition=%d offset=%d schema=%s%n",
                    metadata.topic(), metadata.partition(), metadata.offset(), schema.getFullName());
            }
            producer.flush();
        }
    }
}
