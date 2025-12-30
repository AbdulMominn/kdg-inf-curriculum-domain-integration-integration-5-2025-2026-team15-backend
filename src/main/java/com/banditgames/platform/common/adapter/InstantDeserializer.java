package com.banditgames.platform.common.adapter;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;

public class InstantDeserializer extends JsonDeserializer<Instant> {
    
    @Override
    public Instant deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String text = p.getText();
        if (text == null) {
            return null;
        }
        String s = text.trim();
        // accept numeric epoch-seconds (with optional fractional seconds), e.g. "1767105965.919493"
        if (s.matches("-?\\d+(\\.\\d+)?")) {
            try {
                BigDecimal bd = new BigDecimal(s);
                long seconds = bd.longValue();
                BigDecimal fraction = bd.subtract(new BigDecimal(seconds)).multiply(new BigDecimal(1_000_000_000L));
                long nanos = fraction.longValue();
                return Instant.ofEpochSecond(seconds, nanos);
            } catch (NumberFormatException ex) {
                throw new IOException("Invalid numeric epoch seconds: " + s, ex);
            }
        }

        // try ISO instant first, then fallback to parsing as LocalDateTime (assume UTC)
        try {
            return Instant.parse(s);
        } catch (DateTimeParseException e) {
            try {
                return LocalDateTime.parse(s).toInstant(ZoneOffset.UTC);
            } catch (DateTimeParseException ex) {
                throw new IOException("Unrecognized timestamp format: " + s, ex);
            }
        }
    }
}
