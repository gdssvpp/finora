package com.finora.household;

import com.finora.identity.UserAccount;
import com.finora.identity.UserAccountRepository;
import com.finora.shared.api.error.ConflictException;
import com.finora.shared.api.error.ResourceNotFoundException;
import com.finora.shared.audit.AuditEventWriter;
import com.finora.shared.audit.NewAuditEvent;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HouseholdLifecycleService {

    private final HouseholdRepository householdRepository;
    private final HouseholdMembershipRepository householdMembershipRepository;
    private final PlanLimitService planLimitService;
    private final UserAccountRepository userAccountRepository;
    private final AuditEventWriter auditEventWriter;
    private final Clock clock;

    public HouseholdLifecycleService(
            HouseholdRepository householdRepository,
            HouseholdMembershipRepository householdMembershipRepository,
            PlanLimitService planLimitService,
            UserAccountRepository userAccountRepository,
            AuditEventWriter auditEventWriter,
            Clock clock) {
        this.householdRepository = householdRepository;
        this.householdMembershipRepository = householdMembershipRepository;
        this.planLimitService = planLimitService;
        this.userAccountRepository = userAccountRepository;
        this.auditEventWriter = auditEventWriter;
        this.clock = clock;
    }

    @Transactional
    public void archive(UUID userId, UUID householdId) {
        HouseholdMembership membership = requireOwner(userId, householdId);
        Household household = membership.getHousehold();
        try {
            household.archive(Instant.now(clock));
        } catch (HouseholdAlreadyArchivedException ex) {
            throw new ConflictException(ex.getMessage());
        }
        householdRepository.save(household);
        appendAudit(userId, household, "HOUSEHOLD_ARCHIVED");
    }

    @Transactional
    public void reactivate(UUID userId, UUID householdId) {
        HouseholdMembership membership = requireOwner(userId, householdId);
        Household household = membership.getHousehold();
        planLimitService.assertCanReactivateHousehold(userId);
        try {
            household.reactivate(Instant.now(clock));
        } catch (HouseholdRecoveryWindowEndedException ex) {
            throw new ConflictException(ex.getMessage());
        }
        householdRepository.save(household);
        appendAudit(userId, household, "HOUSEHOLD_REACTIVATED");
    }

    @Transactional
    public void archiveAsSoleOwnerLeave(UUID soleOwnerUserId, Household household) {
        if (householdMembershipRepository.countActiveMembers(household.getId()) != 1) {
            throw new IllegalStateException("Expected sole member household");
        }
        try {
            household.archive(Instant.now(clock));
        } catch (HouseholdAlreadyArchivedException ex) {
            throw new ConflictException(ex.getMessage());
        }
        householdRepository.save(household);
        appendAudit(soleOwnerUserId, household, "HOUSEHOLD_ARCHIVED");
    }

    private HouseholdMembership requireOwner(UUID userId, UUID householdId) {
        HouseholdMembership membership = householdMembershipRepository
                .findByHousehold_IdAndUserId(householdId, userId)
                .orElseThrow(ResourceNotFoundException::new);
        if (membership.getRole() != HouseholdRole.OWNER) {
            throw new AccessDeniedException("Only the owner can manage archive lifecycle");
        }
        return membership;
    }

    private void appendAudit(UUID actorUserId, Household household, String action) {
        UserAccount actor = userAccountRepository.findById(actorUserId).orElseThrow();
        auditEventWriter.append(new NewAuditEvent(
                action,
                "household",
                HouseholdAuditSupport.actor(actor),
                HouseholdAuditSupport.household(household),
                Optional.of(HouseholdAuditSupport.household(household)),
                true,
                Optional.empty()));
    }
}