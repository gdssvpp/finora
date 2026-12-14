package com.finora.card;

import com.finora.shared.money.Money;
import com.finora.shared.persistence.CalendarDateConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "personal_card")
public class PersonalCard {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @Column(name = "owner_user_id", nullable = false, length = 36)
    private UUID ownerUserId;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "card_type", nullable = false, length = 16)
    private PersonalCardType cardType;

    @Column(name = "last_four_digits", nullable = false, length = 4)
    private String lastFourDigits;

    @Convert(converter = CalendarDateConverter.class)
    @Column(name = "expiration_date", nullable = false)
    private LocalDate expirationDate;

    @Column(name = "closing_day")
    private Integer closingDay;

    @Column(name = "due_day")
    private Integer dueDay;

    @Column(name = "credit_limit", precision = 12, scale = 2)
    private BigDecimal creditLimitAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private PersonalCardStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected PersonalCard() {}

    static PersonalCard create(
            UUID ownerUserId,
            String name,
            PersonalCardType cardType,
            String lastFourDigits,
            LocalDate expirationDate,
            Integer closingDay,
            Integer dueDay,
            Money creditLimit,
            Instant now) {
        PersonalCard card = new PersonalCard();
        card.id = UUID.randomUUID();
        card.ownerUserId = ownerUserId;
        card.name = name;
        card.cardType = cardType;
        card.lastFourDigits = lastFourDigits;
        card.expirationDate = expirationDate;
        card.closingDay = closingDay;
        card.dueDay = dueDay;
        card.creditLimitAmount = creditLimit == null ? null : creditLimit.amount();
        card.status = PersonalCardStatus.ACTIVE;
        card.createdAt = now;
        card.updatedAt = now;
        return card;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    public String getName() {
        return name;
    }

    public PersonalCardType getCardType() {
        return cardType;
    }

    public String getLastFourDigits() {
        return lastFourDigits;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public Integer getClosingDay() {
        return closingDay;
    }

    public Integer getDueDay() {
        return dueDay;
    }

    public Money getCreditLimit() {
        return creditLimitAmount == null ? null : Money.of(creditLimitAmount);
    }

    public PersonalCardStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    void update(
            String name,
            PersonalCardType cardType,
            String lastFourDigits,
            LocalDate expirationDate,
            Integer closingDay,
            Integer dueDay,
            Money creditLimit,
            Instant now) {
        this.name = name;
        this.cardType = cardType;
        this.lastFourDigits = lastFourDigits;
        this.expirationDate = expirationDate;
        this.closingDay = closingDay;
        this.dueDay = dueDay;
        this.creditLimitAmount = creditLimit == null ? null : creditLimit.amount();
        this.updatedAt = now;
    }

    void markDeleted(Instant now) {
        this.status = PersonalCardStatus.DELETED;
        this.updatedAt = now;
    }
}