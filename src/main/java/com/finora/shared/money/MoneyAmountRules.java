package com.finora.shared.money;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyAmountRules {

    public static final BigDecimal MAX_AMOUNT = new BigDecimal("999999999.99");
    public static final int SCALE = 2;

    private MoneyAmountRules() {}

    public static boolean isValidOptionalLimit(BigDecimal amount) {
        if (amount == null) {
            return true;
        }
        return isValidAmount(amount);
    }

    public static boolean isValidAmount(BigDecimal amount) {
        if (amount == null) {
            return false;
        }
        if (amount.scale() > SCALE) {
            return false;
        }
        BigDecimal normalized = amount.setScale(SCALE, RoundingMode.UNNECESSARY);
        if (normalized.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }
        return normalized.compareTo(MAX_AMOUNT) <= 0;
    }
}