package com.banditgames.platform.common.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InstantDeserializerTest {

    static record TestBean(@com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = InstantDeserializer.class)
                           Instant timestamp) {}

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void parsesEpochSecondsWithFraction() throws Exception {
        String json = "{ \"timestamp\": \"1767105965.919493\" }";
        TestBean bean = mapper.readValue(json, TestBean.class);
        Instant expected = Instant.ofEpochSecond(1767105965L, 919_493_000L);
        assertEquals(expected, bean.timestamp());
    }

    @Test
    void parsesEpochSecondsInteger() throws Exception {
        String json = "{ \"timestamp\": \"1767105965\" }";
        TestBean bean = mapper.readValue(json, TestBean.class);
        Instant expected = Instant.ofEpochSecond(1767105965L);
        assertEquals(expected, bean.timestamp());
    }

    @Test
    void parsesIsoInstant() throws Exception {
        String json = "{ \"timestamp\": \"2025-12-30T15:46:05.919493Z\" }";
        TestBean bean = mapper.readValue(json, TestBean.class);
        Instant expected = Instant.parse("2025-12-30T15:46:05.919493Z");
        assertEquals(expected, bean.timestamp());
    }

    @Test
    void parsesLocalDateTimeAssumedUtc() throws Exception {
        String json = "{ \"timestamp\": \"2025-12-30T15:46:05.919493\" }";
        TestBean bean = mapper.readValue(json, TestBean.class);
        Instant expected = java.time.LocalDateTime.parse("2025-12-30T15:46:05.919493").toInstant(java.time.ZoneOffset.UTC);
        assertEquals(expected, bean.timestamp());
    }
}
