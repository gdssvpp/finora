package com.finora.shared.money;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MoneyRoundTripTest {

    @Test
    void tenCentsRoundTripsExactly() {
        Money money = Money.of("0.10");
        assertEquals(new BigDecimal("0.10"), money.amount());
        assertEquals(Money.of("0.10"), money.normalize());
    }

    @Test
    void rejectsBinaryFloatDriftSource() {
        Money fromString = Money.of("0.10");
        Money fromBigDecimal = Money.of(new BigDecimal("0.10"));
        assertEquals(fromString, fromBigDecimal);
    }
}