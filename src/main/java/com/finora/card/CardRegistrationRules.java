package com.finora.card;

import com.finora.shared.money.Money;
import com.finora.shared.money.MoneyAmountRules;
import java.time.LocalDate;

public final class CardRegistrationRules {

    private CardRegistrationRules() {}

    public static void validate(CardCommand command) {
        if (command.name() == null || command.name().isBlank() || command.name().length() > 120) {
            throw new IllegalArgumentException("Invalid card name");
        }
        if (CardSensitiveValueRules.containsPanLikeDigitRun(command.name())) {
            throw new IllegalArgumentException("Card credentials are not accepted");
        }
        if (command.lastFourDigits() == null || !command.lastFourDigits().matches("\\d{4}")) {
            throw new IllegalArgumentException("Last four digits must be exactly four numeric characters");
        }
        if (command.expirationDate() == null) {
            throw new IllegalArgumentException("Expiration date is required");
        }
        if (command.type() == PersonalCardType.CREDIT) {
            if (!CardCycleRules.isValidCycleDay(command.closingDay())
                    || !CardCycleRules.isValidCycleDay(command.dueDay())) {
                throw new IllegalArgumentException("Credit cards require closing and due days between 1 and 31");
            }
            if (command.creditLimit() != null
                    && !MoneyAmountRules.isValidOptionalLimit(command.creditLimit().amount())) {
                throw new IllegalArgumentException("Invalid credit limit");
            }
        } else if (command.type() == PersonalCardType.DEBIT) {
            if (command.closingDay() != null || command.dueDay() != null || command.creditLimit() != null) {
                throw new IllegalArgumentException("Debit cards cannot have cycle or limit fields");
            }
        } else {
            throw new IllegalArgumentException("Invalid card type");
        }
    }

    public record CardCommand(
            String name,
            PersonalCardType type,
            String lastFourDigits,
            LocalDate expirationDate,
            Integer closingDay,
            Integer dueDay,
            Money creditLimit) {}
}