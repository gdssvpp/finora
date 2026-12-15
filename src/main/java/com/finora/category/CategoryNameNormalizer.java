package com.finora.category;

import java.util.Locale;

public final class CategoryNameNormalizer {

    private CategoryNameNormalizer() {}

    public static String normalizeKey(String rawName) {
        if (rawName == null) {
            return "";
        }
        String trimmed = rawName.trim().replaceAll("\\s+", " ");
        return trimmed.toLowerCase(Locale.ROOT);
    }

    public static String displayName(String rawName) {
        if (rawName == null) {
            return "";
        }
        return rawName.trim().replaceAll("\\s+", " ");
    }

    public static boolean isValidLength(String rawName) {
        String display = displayName(rawName);
        return !display.isEmpty() && display.length() <= 128;
    }
}