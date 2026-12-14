package com.finora.card;

import com.finora.shared.api.error.ResourceNotFoundException;
import com.finora.shared.money.Money;
import com.finora.shared.money.MoneyAmountRules;
import com.finora.shared.time.FinoraTime;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PersonalCardService {

    private final PersonalCardRepository personalCardRepository;
    private final Clock clock;

    public PersonalCardService(PersonalCardRepository personalCardRepository, Clock clock) {
        this.personalCardRepository = personalCardRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<PersonalCard> listForOwner(UUID ownerUserId) {
        return personalCardRepository.findByOwnerUserIdAndStatusNotOrderByCreatedAtAsc(
                ownerUserId, PersonalCardStatus.DELETED);
    }

    @Transactional(readOnly = true)
    public PersonalCard getForOwner(UUID ownerUserId, UUID cardId) {
        PersonalCard card = personalCardRepository
                .findById(cardId)
                .orElseThrow(ResourceNotFoundException::new);
        assertOwner(card, ownerUserId);
        if (card.getStatus() == PersonalCardStatus.DELETED) {
            throw new ResourceNotFoundException();
        }
        return card;
    }

    @Transactional
    public PersonalCard create(UUID ownerUserId, PersonalCardCommand command) {
        validateCommand(command);
        Instant now = Instant.now(clock);
        PersonalCard card = PersonalCard.create(
                ownerUserId,
                command.name(),
                command.type(),
                command.lastFourDigits(),
                command.expirationDate(),
                command.closingDay(),
                command.dueDay(),
                command.creditLimit(),
                now);
        return personalCardRepository.save(card);
    }

    @Transactional
    public PersonalCard update(UUID ownerUserId, UUID cardId, PersonalCardCommand command) {
        validateCommand(command);
        PersonalCard card = getForOwner(ownerUserId, cardId);
        card.update(
                command.name(),
                command.type(),
                command.lastFourDigits(),
                command.expirationDate(),
                command.closingDay(),
                command.dueDay(),
                command.creditLimit(),
                Instant.now(clock));
        return personalCardRepository.save(card);
    }

    @Transactional
    public void delete(UUID ownerUserId, UUID cardId) {
        PersonalCard card = getForOwner(ownerUserId, cardId);
        card.markDeleted(Instant.now(clock));
        personalCardRepository.save(card);
    }

    public boolean isExpired(PersonalCard card) {
        LocalDate today = FinoraTime.todayInSaoPaulo(clock);
        return PersonalCardExpiration.isExpired(card.getExpirationDate(), today);
    }

    private static void assertOwner(PersonalCard card, UUID ownerUserId) {
        if (!card.getOwnerUserId().equals(ownerUserId)) {
            throw new AccessDeniedException("Cannot access another user's card");
        }
    }

    private static void validateCommand(PersonalCardCommand command) {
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

    public record PersonalCardCommand(
            String name,
            PersonalCardType type,
            String lastFourDigits,
            LocalDate expirationDate,
            Integer closingDay,
            Integer dueDay,
            Money creditLimit) {}
}