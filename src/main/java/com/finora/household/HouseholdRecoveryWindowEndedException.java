package com.finora.household;

public class HouseholdRecoveryWindowEndedException extends RuntimeException {

    public HouseholdRecoveryWindowEndedException() {
        super("Household recovery window has ended");
    }
}