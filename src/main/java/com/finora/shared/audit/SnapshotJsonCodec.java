package com.finora.shared.audit;

import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class SnapshotJsonCodec {

    private final ObjectMapper objectMapper;

    SnapshotJsonCodec(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    String write(IdentitySnapshot snapshot) {
        try {
            return objectMapper.writeValueAsString(snapshot);
        } catch (JacksonException ex) {
            throw new IllegalArgumentException("Invalid audit snapshot", ex);
        }
    }

    public IdentitySnapshot read(String json) {
        try {
            return objectMapper.readValue(json, IdentitySnapshot.class);
        } catch (JacksonException ex) {
            throw new IllegalArgumentException("Corrupt audit snapshot", ex);
        }
    }
}