package com.finora.card;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CardSensitiveValueRulesTest {

    @Test
    void detectsThirteenToNineteenDigitRuns() {
        assertTrue(CardSensitiveValueRules.containsPanLikeDigitRun("4111111111111111"));
        assertTrue(CardSensitiveValueRules.containsPanLikeDigitRun("Card 4111111111111111"));
        assertTrue(CardSensitiveValueRules.containsPanLikeDigitRun("4111 1111 1111 1111"));
        assertTrue(CardSensitiveValueRules.containsPanLikeDigitRun("4111-1111-1111-1111"));
        assertFalse(CardSensitiveValueRules.containsPanLikeDigitRun("1234"));
        assertFalse(CardSensitiveValueRules.containsPanLikeDigitRun("Wallet"));
    }
}