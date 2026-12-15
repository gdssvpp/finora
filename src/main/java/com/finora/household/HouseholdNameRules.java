package com.finora.household;

public final class HouseholdNameRules {

    public static final int MAX_LENGTH = 80;

    private HouseholdNameRules() {}

    public static boolean isValid(String name) {
        if (name == null) {
            return false;
        }
        String trimmed = name.trim();
        return !trimmed.isEmpty() && trimmed.length() <= MAX_LENGTH;
    }

    public static String normalize(String name) {
        return name == null ? null : name.trim();
    }
}