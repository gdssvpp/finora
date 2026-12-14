package com.finora.household;

public class HouseholdFullException extends RuntimeException {

    public static final String MESSAGE = "Esse núcleo está cheio.";

    public HouseholdFullException() {
        super(MESSAGE);
    }
}