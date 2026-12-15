package com.finora.household;

public class HouseholdArchivedException extends RuntimeException {

    public static final String MESSAGE = "Household is archived";

    public HouseholdArchivedException() {
        super(MESSAGE);
    }
}