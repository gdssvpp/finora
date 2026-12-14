package com.finora.shared.audit;

/**
 * Denormalized identity retained on the audit row so events stay interpretable after purge.
 */
public record IdentitySnapshot(String id, String label) {

    public IdentitySnapshot {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("snapshot id is required");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("snapshot label is required");
        }
    }
}