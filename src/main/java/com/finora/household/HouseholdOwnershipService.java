package com.finora.household;

import com.finora.identity.UserAccount;
import com.finora.identity.UserAccountRepository;
import com.finora.shared.api.error.ResourceNotFoundException;
import com.finora.shared.audit.AuditEventWriter;
import com.finora.shared.audit.NewAuditEvent;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HouseholdOwnershipService {

    private final HouseholdMembershipRepository householdMembershipRepository;
    private final UserAccountRepository userAccountRepository;
    private final AuditEventWriter auditEventWriter;

    public HouseholdOwnershipService(
            HouseholdMembershipRepository householdMembershipRepository,
            UserAccountRepository userAccountRepository,
            AuditEventWriter auditEventWriter) {
        this.householdMembershipRepository = householdMembershipRepository;
        this.userAccountRepository = userAccountRepository;
        this.auditEventWriter = auditEventWriter;
    }

    @Transactional
    public void transferOwnership(UUID actingUserId, UUID householdId, UUID targetUserId) {
        if (actingUserId.equals(targetUserId)) {
            throw new IllegalArgumentException("Cannot transfer ownership to yourself");
        }
        HouseholdMembership ownerMembership = householdMembershipRepository
                .findByHousehold_IdAndUserId(householdId, actingUserId)
                .orElseThrow(ResourceNotFoundException::new);
        if (ownerMembership.getRole() != HouseholdRole.OWNER) {
            throw new AccessDeniedException("Only the owner can transfer ownership");
        }
        HouseholdMembership targetMembership = householdMembershipRepository
                .findByHousehold_IdAndUserId(householdId, targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("Target must be an active member"));
        if (targetMembership.getRole() != HouseholdRole.MEMBER) {
            throw new IllegalArgumentException("Target must be an active member");
        }
        if (ownerMembership.getHousehold().getStatus() != HouseholdStatus.ACTIVE) {
            throw new ResourceNotFoundException();
        }

        ownerMembership.demoteToMember();
        targetMembership.promoteToOwner();
        householdMembershipRepository.save(ownerMembership);
        householdMembershipRepository.save(targetMembership);

        UserAccount actor = userAccountRepository.findById(actingUserId).orElseThrow();
        UserAccount target = userAccountRepository.findById(targetUserId).orElseThrow();
        Household household = ownerMembership.getHousehold();

        auditEventWriter.append(new NewAuditEvent(
                "HOUSEHOLD_OWNERSHIP_TRANSFERRED",
                "user",
                HouseholdAuditSupport.actor(actor),
                HouseholdAuditSupport.subjectUser(targetUserId, target.getName()),
                Optional.of(HouseholdAuditSupport.household(household)),
                true,
                Optional.empty()));
    }
}