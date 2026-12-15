package com.finora.household;

import com.finora.shared.api.error.ResourceNotFoundException;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HouseholdService {

    private final HouseholdRepository householdRepository;
    private final HouseholdMembershipRepository householdMembershipRepository;
    private final PlanLimitService planLimitService;
    private final Clock clock;

    public HouseholdService(
            HouseholdRepository householdRepository,
            HouseholdMembershipRepository householdMembershipRepository,
            PlanLimitService planLimitService,
            Clock clock) {
        this.householdRepository = householdRepository;
        this.householdMembershipRepository = householdMembershipRepository;
        this.planLimitService = planLimitService;
        this.clock = clock;
    }

    @Transactional
    public HouseholdView create(UUID userId, String rawName) {
        String name = validateName(rawName);
        planLimitService.assertCanCreateOwnedHousehold(userId);
        Instant now = Instant.now(clock);
        Household household = householdRepository.save(Household.createActive(userId, name, now));
        householdMembershipRepository.save(HouseholdMembership.createOwner(household, userId, now));
        return toView(household, HouseholdRole.OWNER);
    }

    @Transactional(readOnly = true)
    public List<HouseholdView> listForUser(UUID userId) {
        Instant now = Instant.now(clock);
        return householdMembershipRepository
                .findViewableHouseholdsForUser(userId, HouseholdArchivePolicy.archiveListCutoff(now))
                .stream()
                .map(m -> toView(m.getHousehold(), m.getRole()))
                .toList();
    }

    @Transactional(readOnly = true)
    public HouseholdView getForUser(UUID userId, UUID householdId) {
        HouseholdMembership membership = householdMembershipRepository
                .findByHousehold_IdAndUserId(householdId, userId)
                .orElseThrow(ResourceNotFoundException::new);
        Household household = membership.getHousehold();
        if (!HouseholdArchivePolicy.isViewableByMember(household, Instant.now(clock))) {
            throw new ResourceNotFoundException();
        }
        return toView(household, membership.getRole());
    }

    @Transactional
    public HouseholdView rename(UUID userId, UUID householdId, String rawName) {
        String name = validateName(rawName);
        HouseholdMembership membership = householdMembershipRepository
                .findByHousehold_IdAndUserId(householdId, userId)
                .orElseThrow(ResourceNotFoundException::new);
        if (membership.getRole() != HouseholdRole.OWNER) {
            throw new AccessDeniedException("Only the household owner can change settings");
        }
        Household household = membership.getHousehold();
        Household.assertActiveForMutation(household);
        household.rename(name, Instant.now(clock));
        householdRepository.save(household);
        return toView(household, membership.getRole());
    }

    private static String validateName(String rawName) {
        if (!HouseholdNameRules.isValid(rawName)) {
            throw new IllegalArgumentException("Invalid household name");
        }
        return HouseholdNameRules.normalize(rawName);
    }

    private static HouseholdView toView(Household household, HouseholdRole role) {
        return new HouseholdView(
                household.getId(),
                household.getName(),
                household.getStatus(),
                role,
                household.getCreatedAt(),
                household.getUpdatedAt());
    }

    public record HouseholdView(
            UUID id,
            String name,
            HouseholdStatus status,
            HouseholdRole role,
            Instant createdAt,
            Instant updatedAt) {}
}