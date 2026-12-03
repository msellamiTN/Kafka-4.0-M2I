package com.data2ai.academy.avro;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericDatumReader;
import org.apache.avro.generic.GenericDatumWriter;
import org.apache.avro.generic.GenericRecord;
import org.apache.avro.generic.GenericRecordBuilder;
import org.apache.avro.io.BinaryDecoder;
import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.DecoderFactory;
import org.apache.avro.io.EncoderFactory;

public final class OrderAvroSupport {
    private OrderAvroSupport() {}

    public static Schema loadSchema(String resource) throws IOException {
        try (InputStream input = OrderAvroSupport.class.getResourceAsStream(resource)) {
            if (input == null) throw new IllegalArgumentException("Schema resource not found: " + resource);
            return new Schema.Parser().parse(input);
        }
    }

    public static GenericRecord orderV1(Schema schema, String eventId, String orderId,
                                        String customerId, long amountMinor, String eventTime) {
        return new GenericRecordBuilder(schema)
            .set("event_id", eventId)
            .set("event_type", "OrderCreated")
            .set("order_id", orderId)
            .set("customer_id", customerId)
            .set("amount_minor", amountMinor)
            .set("currency", "EUR")
            .set("event_time", eventTime)
            .set("schema_version", 1)
            .build();
    }

    public static GenericRecord orderV2(Schema schema, String eventId, String orderId,
                                        String customerId, long amountMinor, String eventTime,
                                        String channel) {
        return new GenericRecordBuilder(schema)
            .set("event_id", eventId)
            .set("event_type", "OrderCreated")
            .set("order_id", orderId)
            .set("customer_id", customerId)
            .set("amount_minor", amountMinor)
            .set("currency", "EUR")
            .set("event_time", eventTime)
            .set("schema_version", 2)
            .set("channel", channel)
            .build();
    }

    public static byte[] encode(Schema writerSchema, GenericRecord record) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        BinaryEncoder encoder = EncoderFactory.get().binaryEncoder(output, null);
        new GenericDatumWriter<GenericRecord>(writerSchema).write(record, encoder);
        encoder.flush();
        return output.toByteArray();
    }

    public static GenericRecord decode(byte[] payload, Schema writerSchema, Schema readerSchema)
            throws IOException {
        BinaryDecoder decoder = DecoderFactory.get().binaryDecoder(payload, null);
        return new GenericDatumReader<GenericRecord>(writerSchema, readerSchema).read(null, decoder);
    }
}
