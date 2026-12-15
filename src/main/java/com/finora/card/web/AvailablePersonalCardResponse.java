package com.finora.card.web;

import com.finora.card.PersonalCardType;
import java.time.LocalDate;
import java.util.UUID;

public record AvailablePersonalCardResponse(
        UUID id,
        UUID ownerUserId,
        String name,
        PersonalCardType type,
        String lastFourDigits,
        LocalDate expirationDate,
        boolean expired) {}