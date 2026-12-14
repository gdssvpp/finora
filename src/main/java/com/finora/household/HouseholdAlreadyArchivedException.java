package com.finora.household;

public class HouseholdAlreadyArchivedException extends RuntimeException {

    public HouseholdAlreadyArchivedException() {
        super("Household is already archived");
    }
}