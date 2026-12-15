package com.finora.household;

import com.finora.identity.UserAccount;
import com.finora.identity.UserAccountRepository;
import com.finora.shared.api.error.ResourceNotFoundException;
import com.finora.shared.audit.AuditEventWriter;
import com.finora.shared.audit.NewAuditEvent;
import java.time.Clock;
import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HouseholdPermissionService {

    private final HouseholdMembershipRepository householdMembershipRepository;
    private final MemberPermissionOverrideRepository memberPermissionOverrideRepository;
    private final UserAccountRepository userAccountRepository;
    private final AuditEventWriter auditEventWriter;
    private final Clock clock;

    public HouseholdPermissionService(
            HouseholdMembershipRepository householdMembershipRepository,
            MemberPermissionOverrideRepository memberPermissionOverrideRepository,
            UserAccountRepository userAccountRepository,
            AuditEventWriter auditEventWriter,
            Clock clock) {
        this.householdMembershipRepository = householdMembershipRepository;
        this.memberPermissionOverrideRepository = memberPermissionOverrideRepository;
        this.userAccountRepository = userAccountRepository;
        this.auditEventWriter = auditEventWriter;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public boolean hasPermission(UUID userId, UUID householdId, HouseholdPermissionKey permission) {
        HouseholdMembership membership = householdMembershipRepository
                .findByHousehold_IdAndUserId(householdId, userId)
                .orElseThrow(ResourceNotFoundException::new);
        return hasPermission(membership, permission);
    }

    @Transactional(readOnly = true)
    public boolean hasPermission(HouseholdMembership membership, HouseholdPermissionKey permission) {
        if (membership.getHousehold().getStatus() != HouseholdStatus.ACTIVE) {
            return false;
        }
        if (membership.getRole() == HouseholdRole.OWNER) {
            return true;
        }
        return effectivePermissions(membership).get(permission);
    }

    @Transactional(readOnly = true)
    public boolean canViewAuditTrail(UUID userId, UUID householdId) {
        HouseholdMembership membership = householdMembershipRepository
                .findByHousehold_IdAndUserId(householdId, userId)
                .orElseThrow(ResourceNotFoundException::new);
        Instant now = Instant.now(clock);
        if (!HouseholdArchivePolicy.isViewableByMember(membership.getHousehold(), now)) {
            return false;
        }
        if (membership.getRole() == HouseholdRole.OWNER) {
            return true;
        }
        return effectivePermissions(membership).get(HouseholdPermissionKey.AUDIT_VIEW);
    }

    @Transactional
    public void setMemberPermission(
            UUID ownerUserId, UUID householdId, UUID memberUserId, HouseholdPermissionKey permission, boolean granted) {
        if (!permission.ownerMayChangeForMember()) {
            throw new IllegalArgumentException("Permission cannot be changed");
        }
        HouseholdMembership ownerMembership = requireOwner(ownerUserId, householdId);
        Household.assertActiveForMutation(ownerMembership.getHousehold());
        if (memberUserId.equals(ownerUserId)) {
            throw new IllegalArgumentException("Owner permissions are fixed");
        }
        HouseholdMembership memberMembership = householdMembershipRepository
                .findByHousehold_IdAndUserId(householdId, memberUserId)
                .orElseThrow(ResourceNotFoundException::new);
        if (memberMembership.getRole() != HouseholdRole.MEMBER) {
            throw new IllegalArgumentException("Only member permissions can be customized");
        }

        Instant now = Instant.now(clock);
        MemberPermissionOverride override = memberPermissionOverrideRepository
                .findByMembershipIdAndPermissionKey(memberMembership.getId(), permission)
                .orElseGet(() -> MemberPermissionOverride.create(memberMembership.getId(), permission, granted, now));
        override.update(granted, now);
        memberPermissionOverrideRepository.save(override);

        UserAccount actor = userAccountRepository.findById(ownerUserId).orElseThrow();
        auditEventWriter.append(new NewAuditEvent(
                "MEMBER_PERMISSION_UPDATED",
                "membership",
                HouseholdAuditSupport.actor(actor),
                HouseholdAuditSupport.subjectUser(memberUserId, memberUserId.toString()),
                Optional.of(HouseholdAuditSupport.household(ownerMembership.getHousehold())),
                true,
                Optional.of(
                        "{\"permission\":\"%s\",\"granted\":%s}".formatted(permission.name(), granted))));
    }

    @Transactional(readOnly = true)
    public Map<HouseholdPermissionKey, Boolean> effectivePermissions(HouseholdMembership membership) {
        Map<HouseholdPermissionKey, Boolean> effective = new EnumMap<>(HouseholdPermissionKey.class);
        for (HouseholdPermissionKey key : HouseholdPermissionKey.values()) {
            effective.put(key, key.memberDefaultGranted());
        }
        for (MemberPermissionOverride override :
                memberPermissionOverrideRepository.findByMembershipId(membership.getId())) {
            effective.put(override.getPermissionKey(), override.isGranted());
        }
        return effective;
    }

    private HouseholdMembership requireOwner(UUID userId, UUID householdId) {
        HouseholdMembership membership = householdMembershipRepository
                .findByHousehold_IdAndUserId(householdId, userId)
                .orElseThrow(ResourceNotFoundException::new);
        if (membership.getRole() != HouseholdRole.OWNER) {
            throw new AccessDeniedException("Only the owner can manage permissions");
        }
        return membership;
    }
}