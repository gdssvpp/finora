package com.finora.card;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CardSensitiveValueRules {

    private static final Pattern DIGIT_RUN = Pattern.compile("\\d+");

    private CardSensitiveValueRules() {}

    public static boolean containsPanLikeDigitRun(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        if (hasPanLikeDigitRunIn(value)) {
            return true;
        }
        String withoutSpacesOrHyphens = value.replace(" ", "").replace("-", "");
        return hasPanLikeDigitRunIn(withoutSpacesOrHyphens);
    }

    private static boolean hasPanLikeDigitRunIn(String value) {
        Matcher matcher = DIGIT_RUN.matcher(value);
        while (matcher.find()) {
            int length = matcher.group().length();
            if (length >= 13 && length <= 19) {
                return true;
            }
        }
        return false;
    }
}