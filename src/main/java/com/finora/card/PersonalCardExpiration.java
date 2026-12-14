package com.finora.card;

import java.time.LocalDate;

public final class PersonalCardExpiration {

    private PersonalCardExpiration() {}

    public static boolean isExpired(LocalDate expirationDate, LocalDate todayInSaoPaulo) {
        return todayInSaoPaulo.isAfter(expirationDate);
    }
}