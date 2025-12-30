package com.banditgames.platform.players.adapter.in.messaging;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

import java.io.IOException;
import java.time.Instant;

public class FlexibleInstantDeserializer extends StdDeserializer<Instant> {
    public FlexibleInstantDeserializer() {
        super(Instant.class);
    }

    @Override
    public Instant deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonToken t = p.currentToken();
        if (t == JsonToken.VALUE_NUMBER_INT || t == JsonToken.VALUE_NUMBER_FLOAT) {
            double d = p.getDoubleValue();
            long seconds = (long) d;
            long nanos = (long) ((d - seconds) * 1_000_000_000L);
            return Instant.ofEpochSecond(seconds, nanos);
        } else if (t == JsonToken.VALUE_STRING) {
            String s = p.getText().trim();
            if (s.isEmpty()) {
                return null;
            }
            // Try ISO-8601 first
            try {
                return Instant.parse(s);
            } catch (Exception ignored) {
            }
            // Try numeric string (seconds with optional fraction)
            try {
                double d = Double.parseDouble(s);
                long seconds = (long) d;
                long nanos = (long) ((d - seconds) * 1_000_000_000L);
                return Instant.ofEpochSecond(seconds, nanos);
            } catch (Exception ex) {
                throw JsonMappingException.from(p, "Cannot parse Instant from string: " + s);
            }
        } else if (t == JsonToken.VALUE_NULL) {
            return null;
        }

        throw JsonMappingException.from(p, "Unsupported token for Instant deserialization: " + t);
    }
}