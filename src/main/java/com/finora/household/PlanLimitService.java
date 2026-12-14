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

    @Transactional(readOnly = true)
    public void assertCanCreateOwnedHousehold(UUID userId) {
        UserAccount user = userAccountRepository.findById(userId).orElseThrow();
        PlanCatalog limits = planCatalogRepository
                .findByCode(user.getPlanCode())
                .orElseThrow(() -> new IllegalStateException("Missing plan catalog for " + user.getPlanCode()));

        long owned = householdMembershipRepository.countActiveByUserIdAndRole(userId, HouseholdRole.OWNER);
        long total = householdMembershipRepository.countActiveByUserId(userId);

        if (owned + 1 > limits.getMaxOwnedHouseholds() || total + 1 > limits.getMaxTotalHouseholds()) {
            throw new ConflictException("Plan household limit reached");
        }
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