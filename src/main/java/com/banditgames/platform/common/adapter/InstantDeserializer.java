package com.banditgames.platform.common.adapter;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class InstantDeserializer extends JsonDeserializer<Instant> {
    
    @Override
    public Instant deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String text = p.getText();
        // parse as LocalDateTime and convert to Instant assuming UTC
        return LocalDateTime.parse(text).toInstant(ZoneOffset.UTC);
    }
}
