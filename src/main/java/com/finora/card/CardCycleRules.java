package com.finora.card;

public final class CardCycleRules {

    private CardCycleRules() {}

    public static boolean isValidCycleDay(Integer day) {
        return day != null && day >= 1 && day <= 31;
    }
}