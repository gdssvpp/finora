package com.finora.card;

import com.finora.household.Household;
import com.finora.household.HouseholdArchivePolicy;
import com.finora.household.HouseholdMembership;
import com.finora.household.HouseholdMembershipRepository;
import com.finora.household.HouseholdRepository;
import com.finora.shared.api.error.ResourceNotFoundException;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PersonalCardAvailabilityService {

    private final PersonalCardRepository personalCardRepository;
    private final PersonalCardHouseholdAvailabilityRepository availabilityRepository;
    private final HouseholdRepository householdRepository;
    private final HouseholdMembershipRepository householdMembershipRepository;
    private final PersonalCardService personalCardService;
    private final Clock clock;

    public PersonalCardAvailabilityService(
            PersonalCardRepository personalCardRepository,
            PersonalCardHouseholdAvailabilityRepository availabilityRepository,
            HouseholdRepository householdRepository,
            HouseholdMembershipRepository householdMembershipRepository,
            PersonalCardService personalCardService,
            Clock clock) {
        this.personalCardRepository = personalCardRepository;
        this.availabilityRepository = availabilityRepository;
        this.householdRepository = householdRepository;
        this.householdMembershipRepository = householdMembershipRepository;
        this.personalCardService = personalCardService;
        this.clock = clock;
    }

    @Transactional
    public void setAvailability(UUID ownerUserId, UUID cardId, UUID householdId, boolean available) {
        PersonalCard card = personalCardService.getForOwner(ownerUserId, cardId);
        Household household = householdRepository.findById(householdId).orElseThrow(ResourceNotFoundException::new);
        requireOwnerMembership(ownerUserId, householdId);
        Household.assertActiveForMutation(household);

        if (!available) {
            availabilityRepository
                    .findByPersonalCardIdAndHouseholdId(cardId, householdId)
                    .ifPresent(availabilityRepository::delete);
            return;
        }

        if (availabilityRepository.existsByPersonalCardIdAndHouseholdId(cardId, householdId)) {
            return;
        }
        availabilityRepository.save(
                PersonalCardHouseholdAvailability.create(card, household, Instant.now(clock)));
    }

    @Transactional(readOnly = true)
    public List<AvailablePersonalCardView> listAvailableInHousehold(UUID memberUserId, UUID householdId) {
        requireActiveMember(memberUserId, householdId);
        return availabilityRepository.findByHouseholdId(householdId).stream()
                .map(row -> {
                    PersonalCard card = row.getPersonalCard();
                    if (card.getStatus() == PersonalCardStatus.DELETED) {
                        return null;
                    }
                    return new AvailablePersonalCardView(
                            card.getId(),
                            card.getOwnerUserId(),
                            card.getName(),
                            card.getCardType(),
                            card.getLastFourDigits(),
                            card.getExpirationDate(),
                            personalCardService.isExpired(card));
                })
                .filter(view -> view != null)
                .toList();
    }

    @Transactional
    public void revokeAllForOwnerInHousehold(UUID ownerUserId, UUID householdId) {
        List<PersonalCardHouseholdAvailability> rows = availabilityRepository.findByHouseholdId(householdId);
        for (PersonalCardHouseholdAvailability row : rows) {
            if (row.getPersonalCard().getOwnerUserId().equals(ownerUserId)) {
                availabilityRepository.delete(row);
            }
        }
    }

    @Transactional(readOnly = true)
    public boolean isAvailableForNewUse(UUID cardId, UUID householdId) {
        PersonalCard card = personalCardRepository.findById(cardId).orElseThrow(ResourceNotFoundException::new);
        if (card.getStatus() == PersonalCardStatus.DELETED) {
            return false;
        }
        return availabilityRepository.existsByPersonalCardIdAndHouseholdId(cardId, householdId);
    }

    private void requireOwnerMembership(UUID ownerUserId, UUID householdId) {
        householdMembershipRepository
                .findByHousehold_IdAndUserId(householdId, ownerUserId)
                .orElseThrow(() -> new AccessDeniedException("Must be a household member to share a personal card"));
    }

    private void requireActiveMember(UUID userId, UUID householdId) {
        HouseholdMembership membership = householdMembershipRepository
                .findByHousehold_IdAndUserId(householdId, userId)
                .orElseThrow(ResourceNotFoundException::new);
        Instant now = Instant.now(clock);
        if (!HouseholdArchivePolicy.isViewableByMember(membership.getHousehold(), now)) {
            throw new ResourceNotFoundException();
        }
    }

    public record AvailablePersonalCardView(
            UUID id,
            UUID ownerUserId,
            String name,
            PersonalCardType type,
            String lastFourDigits,
            java.time.LocalDate expirationDate,
            boolean expired) {}
}