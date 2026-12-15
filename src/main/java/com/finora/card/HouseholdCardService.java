package com.finora.card;

import com.finora.household.Household;
import com.finora.household.HouseholdArchivePolicy;
import com.finora.household.HouseholdMembership;
import com.finora.household.HouseholdMembershipRepository;
import com.finora.household.HouseholdPermissionKey;
import com.finora.household.HouseholdPermissionService;
import com.finora.household.HouseholdRepository;
import com.finora.shared.api.error.ResourceNotFoundException;
import com.finora.shared.time.FinoraTime;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HouseholdCardService {

    private final HouseholdRepository householdRepository;
    private final HouseholdMembershipRepository householdMembershipRepository;
    private final HouseholdCardRepository householdCardRepository;
    private final HouseholdPermissionService householdPermissionService;
    private final Clock clock;

    public HouseholdCardService(
            HouseholdRepository householdRepository,
            HouseholdMembershipRepository householdMembershipRepository,
            HouseholdCardRepository householdCardRepository,
            HouseholdPermissionService householdPermissionService,
            Clock clock) {
        this.householdRepository = householdRepository;
        this.householdMembershipRepository = householdMembershipRepository;
        this.householdCardRepository = householdCardRepository;
        this.householdPermissionService = householdPermissionService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<HouseholdCard> listForMember(UUID userId, UUID householdId) {
        requireActiveMember(userId, householdId);
        return householdCardRepository.findByHousehold_IdAndStatusNotOrderByCreatedAtAsc(
                householdId, PersonalCardStatus.DELETED);
    }

    @Transactional(readOnly = true)
    public HouseholdCard getForMember(UUID userId, UUID householdId, UUID cardId) {
        requireActiveMember(userId, householdId);
        return requireVisibleCard(householdId, cardId);
    }

    @Transactional
    public HouseholdCard create(UUID actorUserId, UUID householdId, CardRegistrationRules.CardCommand command) {
        Household household = householdRepository.findById(householdId).orElseThrow(ResourceNotFoundException::new);
        requireCardManage(actorUserId, householdId);
        Household.assertActiveForMutation(household);
        CardRegistrationRules.validate(command);
        Instant now = Instant.now(clock);
        HouseholdCard card = HouseholdCard.create(
                household,
                command.name(),
                command.type(),
                command.lastFourDigits(),
                command.expirationDate(),
                command.closingDay(),
                command.dueDay(),
                command.creditLimit(),
                now);
        return householdCardRepository.save(card);
    }

    @Transactional
    public HouseholdCard update(
            UUID actorUserId, UUID householdId, UUID cardId, CardRegistrationRules.CardCommand command) {
        Household household = householdRepository.findById(householdId).orElseThrow(ResourceNotFoundException::new);
        requireCardManage(actorUserId, householdId);
        Household.assertActiveForMutation(household);
        CardRegistrationRules.validate(command);
        HouseholdCard card = requireVisibleCard(householdId, cardId);
        card.update(
                command.name(),
                command.type(),
                command.lastFourDigits(),
                command.expirationDate(),
                command.closingDay(),
                command.dueDay(),
                command.creditLimit(),
                Instant.now(clock));
        return householdCardRepository.save(card);
    }

    @Transactional
    public void delete(UUID actorUserId, UUID householdId, UUID cardId) {
        Household household = householdRepository.findById(householdId).orElseThrow(ResourceNotFoundException::new);
        requireCardManage(actorUserId, householdId);
        Household.assertActiveForMutation(household);
        HouseholdCard card = requireVisibleCard(householdId, cardId);
        card.markDeleted(Instant.now(clock));
        householdCardRepository.save(card);
    }

    public boolean isExpired(HouseholdCard card) {
        LocalDate today = FinoraTime.todayInSaoPaulo(clock);
        return PersonalCardExpiration.isExpired(card.getExpirationDate(), today);
    }

    private HouseholdCard requireVisibleCard(UUID householdId, UUID cardId) {
        HouseholdCard card = householdCardRepository
                .findByIdAndHousehold_Id(cardId, householdId)
                .orElseThrow(ResourceNotFoundException::new);
        if (card.getStatus() == PersonalCardStatus.DELETED) {
            throw new ResourceNotFoundException();
        }
        return card;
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

    private void requireCardManage(UUID actorUserId, UUID householdId) {
        if (!householdPermissionService.hasPermission(actorUserId, householdId, HouseholdPermissionKey.CARD_MANAGE)) {
            throw new AccessDeniedException("Household card management is not allowed");
        }
    }
}