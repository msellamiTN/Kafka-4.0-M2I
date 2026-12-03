package com.data2ai.academy.avro;

import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.time.Instant;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericRecord;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class AvroSchemaResolutionTest {
    private static Schema v1;
    private static Schema v2;
    private static Schema incompatible;

    @BeforeAll
    static void loadSchemas() throws IOException {
        v1 = OrderAvroSupport.loadSchema("/avro/order-v1.avsc");
        v2 = OrderAvroSupport.loadSchema("/avro/order-v2.avsc");
        incompatible = OrderAvroSupport.loadSchema("/avro/order-incompatible.avsc");
    }

    @Test
    void newReaderReadsOldWriterUsingDefaultForNewField() throws Exception {
        GenericRecord writerRecord = OrderAvroSupport.orderV1(
            v1, "event-1", "order-1", "customer-1", 2599, Instant.parse("2026-12-03T10:00:00Z").toString());
        byte[] payload = OrderAvroSupport.encode(v1, writerRecord);

        GenericRecord readerRecord = OrderAvroSupport.decode(payload, v1, v2);

        assertEquals("order-1", readerRecord.get("order_id").toString());
        assertNull(readerRecord.get("channel"));
    }

    @Test
    void oldReaderIgnoresFieldAddedByNewWriter() throws Exception {
        GenericRecord writerRecord = OrderAvroSupport.orderV2(
            v2, "event-2", "order-2", "customer-2", 3999,
            Instant.parse("2026-12-03T10:01:00Z").toString(), "mobile");
        byte[] payload = OrderAvroSupport.encode(v2, writerRecord);

        GenericRecord readerRecord = OrderAvroSupport.decode(payload, v2, v1);

        assertEquals("order-2", readerRecord.get("order_id").toString());
        assertEquals(3999L, readerRecord.get("amount_minor"));
    }

    @Test
    void incompatibleAmountTypeFailsResolution() throws Exception {
        GenericRecord writerRecord = OrderAvroSupport.orderV1(
            v1, "event-3", "order-3", "customer-3", 4999, Instant.parse("2026-12-03T10:02:00Z").toString());
        byte[] payload = OrderAvroSupport.encode(v1, writerRecord);
        assertThrows(Exception.class, () -> OrderAvroSupport.decode(payload, v1, incompatible));
    }
}
