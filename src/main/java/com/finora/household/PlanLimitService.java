package com.finora.household;

import com.finora.identity.UserAccount;
import com.finora.identity.UserAccountRepository;
import com.finora.shared.api.error.ConflictException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlanLimitService {

    private final UserAccountRepository userAccountRepository;
    private final PlanCatalogRepository planCatalogRepository;
    private final HouseholdMembershipRepository householdMembershipRepository;

    public PlanLimitService(
            UserAccountRepository userAccountRepository,
            PlanCatalogRepository planCatalogRepository,
            HouseholdMembershipRepository householdMembershipRepository) {
        this.userAccountRepository = userAccountRepository;
        this.planCatalogRepository = planCatalogRepository;
        this.householdMembershipRepository = householdMembershipRepository;
    }

    @Transactional
    public void assertCanCreateOwnedHousehold(UUID userId) {
        lockUser(userId);
        PlanCatalog limits = limitsFor(userId);
        ActiveHouseholdCounts counts = counts(userId);
        if (counts.owned() + 1 > limits.getMaxOwnedHouseholds() || counts.total() + 1 > limits.getMaxTotalHouseholds()) {
            throw new ConflictException("Plan household limit reached");
        }
    }

    @Transactional
    public void assertCanJoinHousehold(UUID userId) {
        lockUser(userId);
        PlanCatalog limits = limitsFor(userId);
        ActiveHouseholdCounts counts = counts(userId);
        if (counts.joined() + 1 > limits.getMaxJoinedHouseholds() || counts.total() + 1 > limits.getMaxTotalHouseholds()) {
            throw new ConflictException("Plan household limit reached");
        }
    }

    @Transactional
    public void assertCanReactivateHousehold(UUID userId) {
        lockUser(userId);
        PlanCatalog limits = limitsFor(userId);
        ActiveHouseholdCounts counts = counts(userId);
        if (counts.owned() + 1 > limits.getMaxOwnedHouseholds()
                || counts.total() + 1 > limits.getMaxTotalHouseholds()) {
            throw new ConflictException("Plan household limit reached");
        }
    }

    private void lockUser(UUID userId) {
        userAccountRepository.findByIdForUpdate(userId).orElseThrow();
    }

    private PlanCatalog limitsFor(UUID userId) {
        UserAccount user = userAccountRepository.findById(userId).orElseThrow();
        return planCatalogRepository
                .findByCode(user.getPlanCode())
                .orElseThrow(() -> new IllegalStateException("Missing plan catalog for " + user.getPlanCode()));
    }

    @Transactional(readOnly = true)
    public ActiveHouseholdCounts counts(UUID userId) {
        long owned = householdMembershipRepository.countActiveByUserIdAndRole(userId, HouseholdRole.OWNER);
        long joined = householdMembershipRepository.countActiveByUserIdAndRole(userId, HouseholdRole.MEMBER);
        long total = householdMembershipRepository.countActiveByUserId(userId);
        return new ActiveHouseholdCounts(owned, joined, total);
    }

    public record ActiveHouseholdCounts(long owned, long joined, long total) {}
}