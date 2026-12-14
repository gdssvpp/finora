package com.finora.household;

import com.finora.identity.UserAccount;
import com.finora.identity.UserAccountRepository;
import com.finora.shared.api.error.ResourceNotFoundException;
import com.finora.shared.audit.AuditEventWriter;
import com.finora.shared.audit.NewAuditEvent;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HouseholdInvitationService {

    public static final int MAX_ACTIVE_MEMBERS = 10;
    public static final int CODE_TTL_MINUTES = 15;
    public static final int MAX_FAILED_REDEMPTIONS = 5;
    public static final int FAILURE_WINDOW_MINUTES = 15;

    private final HouseholdInvitationRepository householdInvitationRepository;
    private final InvitationRedemptionFailureRepository redemptionFailureRepository;
    private final HouseholdRepository householdRepository;
    private final HouseholdMembershipRepository householdMembershipRepository;
    private final PlanLimitService planLimitService;
    private final UserAccountRepository userAccountRepository;
    private final AuditEventWriter auditEventWriter;
    private final Clock clock;
    private final SecureRandom secureRandom = new SecureRandom();

    public HouseholdInvitationService(
            HouseholdInvitationRepository householdInvitationRepository,
            InvitationRedemptionFailureRepository redemptionFailureRepository,
            HouseholdRepository householdRepository,
            HouseholdMembershipRepository householdMembershipRepository,
            PlanLimitService planLimitService,
            UserAccountRepository userAccountRepository,
            AuditEventWriter auditEventWriter,
            Clock clock) {
        this.householdInvitationRepository = householdInvitationRepository;
        this.redemptionFailureRepository = redemptionFailureRepository;
        this.householdRepository = householdRepository;
        this.householdMembershipRepository = householdMembershipRepository;
        this.planLimitService = planLimitService;
        this.userAccountRepository = userAccountRepository;
        this.auditEventWriter = auditEventWriter;
        this.clock = clock;
    }

    @Transactional
    public String generateCode(UUID ownerUserId, UUID householdId) {
        HouseholdMembership owner = householdMembershipRepository
                .findByHousehold_IdAndUserId(householdId, ownerUserId)
                .orElseThrow(ResourceNotFoundException::new);
        if (owner.getRole() != HouseholdRole.OWNER) {
            throw new AccessDeniedException("Only the owner can manage invitations");
        }
        if (owner.getHousehold().getStatus() != HouseholdStatus.ACTIVE) {
            throw new ResourceNotFoundException();
        }
        Instant now = Instant.now(clock);
        householdInvitationRepository.findByHouseholdIdAndCancelledAtIsNull(householdId).forEach(invitation -> {
            invitation.cancel(now);
            householdInvitationRepository.save(invitation);
        });

        String rawCode = randomCode();
        HouseholdInvitation invitation = HouseholdInvitation.create(
                householdId,
                InvitationCodeHasher.hash(rawCode),
                ownerUserId,
                now,
                now.plus(CODE_TTL_MINUTES, ChronoUnit.MINUTES));
        householdInvitationRepository.save(invitation);

        UserAccount actor = userAccountRepository.findById(ownerUserId).orElseThrow();
        auditEventWriter.append(new NewAuditEvent(
                "HOUSEHOLD_INVITATION_GENERATED",
                "household",
                HouseholdAuditSupport.actor(actor),
                HouseholdAuditSupport.household(owner.getHousehold()),
                Optional.of(HouseholdAuditSupport.household(owner.getHousehold())),
                true,
                Optional.empty()));
        return rawCode;
    }

    @Transactional
    public void redeem(UUID userId, String rawCode) {
        Instant now = Instant.now(clock);
        if (redemptionFailureRepository.countFailuresSince(
                        userId, now.minus(FAILURE_WINDOW_MINUTES, ChronoUnit.MINUTES))
                >= MAX_FAILED_REDEMPTIONS) {
            throw new ResourceNotFoundException();
        }
        HouseholdInvitation invitation = householdInvitationRepository
                .findByCodeHash(InvitationCodeHasher.hash(rawCode))
                .orElseGet(() -> {
                    recordFailure(userId, now);
                    throw new ResourceNotFoundException();
                });
        if (!invitation.isValidAt(now)) {
            recordFailure(userId, now);
            throw new ResourceNotFoundException();
        }

        Household household = householdRepository
                .findByIdForUpdate(invitation.getHouseholdId())
                .orElseThrow(ResourceNotFoundException::new);
        if (household.getStatus() != HouseholdStatus.ACTIVE) {
            recordFailure(userId, now);
            throw new ResourceNotFoundException();
        }
        if (householdMembershipRepository.findByHousehold_IdAndUserId(household.getId(), userId).isPresent()) {
            return;
        }
        if (householdMembershipRepository.countActiveMembers(household.getId()) >= MAX_ACTIVE_MEMBERS) {
            throw new HouseholdFullException();
        }
        planLimitService.assertCanJoinHousehold(userId);

        householdMembershipRepository.save(HouseholdMembership.createMember(household, userId, now));

        UserAccount actor = userAccountRepository.findById(userId).orElseThrow();
        auditEventWriter.append(new NewAuditEvent(
                "HOUSEHOLD_INVITATION_REDEEMED",
                "household",
                HouseholdAuditSupport.actor(actor),
                HouseholdAuditSupport.household(household),
                Optional.of(HouseholdAuditSupport.household(household)),
                true,
                Optional.empty()));
    }

    private void recordFailure(UUID userId, Instant now) {
        redemptionFailureRepository.save(InvitationRedemptionFailure.record(userId, now));
    }

    private String randomCode() {
        byte[] bytes = new byte[18];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}