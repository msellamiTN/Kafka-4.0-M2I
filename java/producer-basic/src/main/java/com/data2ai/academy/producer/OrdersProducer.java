package com.data2ai.academy.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.atomic.LongAdder;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringSerializer;

public final class OrdersProducer implements AutoCloseable {
    private final Producer<String, String> producer;
    private final ObjectMapper mapper = new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private final String topic;
    private final LongAdder delivered = new LongAdder();
    private final LongAdder failed = new LongAdder();

    public OrdersProducer(Properties properties, String topic) {
        this(new org.apache.kafka.clients.producer.KafkaProducer<>(properties), topic);
    }

    OrdersProducer(Producer<String, String> producer, String topic) {
        this.producer = producer;
        this.topic = topic;
    }

    public static Properties defaultProperties(String bootstrapServers, String clientId) {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.CLIENT_ID_CONFIG, clientId);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        props.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "lz4");
        props.put(ProducerConfig.LINGER_MS_CONFIG, 10);
        props.put(ProducerConfig.BATCH_SIZE_CONFIG, 32_768);
        return props;
    }

    public void send(OrderCreated event) throws Exception {
        String json = mapper.writeValueAsString(event);
        ProducerRecord<String, String> record = new ProducerRecord<>(topic, event.orderId(), json);
        producer.send(record, (metadata, exception) -> {
            if (exception != null) {
                failed.increment();
                System.err.printf("DELIVERY_FAILED eventId=%s orderId=%s error=%s%n",
                    event.eventId(), event.orderId(), exception.getMessage());
                return;
            }
            delivered.increment();
            logDelivery(metadata, event);
        });
    }

    private static void logDelivery(RecordMetadata metadata, OrderCreated event) {
        System.out.printf("DELIVERED eventId=%s orderId=%s topic=%s partition=%d offset=%d%n",
            event.eventId(), event.orderId(), metadata.topic(), metadata.partition(), metadata.offset());
    }

    public void flush(Duration timeout) { producer.flush(timeout); }
    public long deliveredCount() { return delivered.sum(); }
    public long failedCount() { return failed.sum(); }

    @Override public void close() { producer.close(Duration.ofSeconds(10)); }

    public static void main(String[] args) throws Exception {
        String bootstrap = System.getenv().getOrDefault("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092");
        String topic = System.getenv().getOrDefault("KAFKA_TOPIC", "retail.orders");
        int count = args.length > 0 ? Integer.parseInt(args[0]) : 10;
        if (count < 1) throw new IllegalArgumentException("count must be >= 1");
        try (OrdersProducer orders = new OrdersProducer(defaultProperties(bootstrap, "retail-orders-producer"), topic)) {
            for (int i = 1; i <= count; i++) {
                orders.send(OrderCreated.create("ORD-" + i, "CUST-" + String.format("%04d", i % 25),
                    1000L + i * 25L, "EUR"));
            }
            orders.flush(Duration.ofSeconds(30));
            System.out.printf("SUMMARY delivered=%d failed=%d%n", orders.deliveredCount(), orders.failedCount());
            if (orders.failedCount() > 0 || orders.deliveredCount() != count) {
                throw new IllegalStateException("Producer delivery incomplete");
            }
        }
    }
}
