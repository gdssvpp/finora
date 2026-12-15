package com.finora.card;

import com.finora.household.Household;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "personal_card_household_availability")
@IdClass(PersonalCardHouseholdAvailability.Key.class)
public class PersonalCardHouseholdAvailability {

    @Id
    @Convert(disableConversion = true)
    @Column(name = "personal_card_id", nullable = false, length = 36)
    private UUID personalCardId;

    @Id
    @Convert(disableConversion = true)
    @Column(name = "household_id", nullable = false, length = 36)
    private UUID householdId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "personal_card_id", nullable = false, insertable = false, updatable = false)
    private PersonalCard personalCard;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "household_id", nullable = false, insertable = false, updatable = false)
    private Household household;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected PersonalCardHouseholdAvailability() {}

    static PersonalCardHouseholdAvailability create(PersonalCard card, Household household, Instant now) {
        PersonalCardHouseholdAvailability row = new PersonalCardHouseholdAvailability();
        row.personalCardId = card.getId();
        row.householdId = household.getId();
        row.personalCard = card;
        row.household = household;
        row.createdAt = now;
        return row;
    }

    public UUID getPersonalCardId() {
        return personalCardId;
    }

    public UUID getHouseholdId() {
        return householdId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public PersonalCard getPersonalCard() {
        return personalCard;
    }

    public static class Key implements Serializable {
        private UUID personalCardId;
        private UUID householdId;

        public Key() {}

        public Key(UUID personalCardId, UUID householdId) {
            this.personalCardId = personalCardId;
            this.householdId = householdId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Key key)) {
                return false;
            }
            return Objects.equals(personalCardId, key.personalCardId) && Objects.equals(householdId, key.householdId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(personalCardId, householdId);
        }
    }
}