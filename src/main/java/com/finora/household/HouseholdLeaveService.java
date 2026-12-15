package com.finora.household;

import com.finora.card.PersonalCardAvailabilityService;
import com.finora.identity.UserAccount;
import com.finora.identity.UserAccountRepository;
import com.finora.shared.api.error.ConflictException;
import com.finora.shared.api.error.ResourceNotFoundException;
import com.finora.shared.audit.AuditEventWriter;
import com.finora.shared.audit.NewAuditEvent;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HouseholdLeaveService {

    private final HouseholdMembershipRepository householdMembershipRepository;
    private final HouseholdLifecycleService householdLifecycleService;
    private final UserAccountRepository userAccountRepository;
    private final AuditEventWriter auditEventWriter;
    private final PersonalCardAvailabilityService personalCardAvailabilityService;

    public HouseholdLeaveService(
            HouseholdMembershipRepository householdMembershipRepository,
            HouseholdLifecycleService householdLifecycleService,
            UserAccountRepository userAccountRepository,
            AuditEventWriter auditEventWriter,
            PersonalCardAvailabilityService personalCardAvailabilityService) {
        this.householdMembershipRepository = householdMembershipRepository;
        this.householdLifecycleService = householdLifecycleService;
        this.userAccountRepository = userAccountRepository;
        this.auditEventWriter = auditEventWriter;
        this.personalCardAvailabilityService = personalCardAvailabilityService;
    }

    @Transactional
    public void leave(UUID userId, UUID householdId) {
        HouseholdMembership membership = householdMembershipRepository
                .findByHousehold_IdAndUserId(householdId, userId)
                .orElseThrow(ResourceNotFoundException::new);
        Household household = membership.getHousehold();
        Household.assertActiveForMutation(household);

        if (membership.getRole() == HouseholdRole.OWNER) {
            if (householdMembershipRepository.countMembers(householdId) > 1) {
                throw new ConflictException("Transfer ownership before leaving the household");
            }
            personalCardAvailabilityService.revokeAllForOwnerInHousehold(userId, householdId);
            householdLifecycleService.archiveAsSoleOwnerLeave(userId, household);
            return;
        }

        personalCardAvailabilityService.revokeAllForOwnerInHousehold(userId, householdId);
        householdMembershipRepository.delete(membership);
        UserAccount actor = userAccountRepository.findById(userId).orElseThrow();
        auditEventWriter.append(new NewAuditEvent(
                "HOUSEHOLD_MEMBER_LEFT",
                "user",
                HouseholdAuditSupport.actor(actor),
                HouseholdAuditSupport.subjectUser(userId, actor.getName()),
                Optional.of(HouseholdAuditSupport.household(household)),
                true,
                Optional.empty()));
    }
}