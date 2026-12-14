package com.finora.card;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PersonalCardExpirationTest {

    @Test
    void notExpiredOnExpirationDateInSaoPaulo() {
        LocalDate expiration = LocalDate.of(2030, 6, 30);
        assertFalse(PersonalCardExpiration.isExpired(expiration, expiration));
    }

    @Test
    void expiredStartingDayAfterExpirationDate() {
        LocalDate expiration = LocalDate.of(2030, 6, 30);
        assertTrue(PersonalCardExpiration.isExpired(expiration, expiration.plusDays(1)));
    }
}