package com.finora.shared.api.error;

public class ConflictException extends RuntimeException {

    public ConflictException() {
        super("Conflict with current state");
    }

    public ConflictException(String message) {
        super(message);
    }
}