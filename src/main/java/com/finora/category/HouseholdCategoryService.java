package com.finora.category;

import com.finora.household.Household;
import com.finora.household.HouseholdAuditSupport;
import com.finora.household.HouseholdPermissionKey;
import com.finora.household.HouseholdPermissionService;
import com.finora.household.HouseholdArchivePolicy;
import com.finora.household.HouseholdMembership;
import com.finora.household.HouseholdMembershipRepository;
import com.finora.household.HouseholdRepository;
import com.finora.identity.UserAccount;
import com.finora.identity.UserAccountRepository;
import com.finora.shared.api.error.ConflictException;
import com.finora.shared.api.error.ResourceNotFoundException;
import com.finora.shared.audit.AuditEventWriter;
import com.finora.shared.audit.NewAuditEvent;
import com.finora.shared.persistence.DataIntegrityViolations;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HouseholdCategoryService {

    private final HouseholdRepository householdRepository;
    private final HouseholdMembershipRepository householdMembershipRepository;
    private final HouseholdCategoryRepository householdCategoryRepository;
    private final HouseholdPermissionService householdPermissionService;
    private final CategoryCatalogService categoryCatalogService;
    private final CategoryReservedNames categoryReservedNames;
    private final UserAccountRepository userAccountRepository;
    private final AuditEventWriter auditEventWriter;
    private final Clock clock;

    public HouseholdCategoryService(
            HouseholdRepository householdRepository,
            HouseholdMembershipRepository householdMembershipRepository,
            HouseholdCategoryRepository householdCategoryRepository,
            HouseholdPermissionService householdPermissionService,
            CategoryCatalogService categoryCatalogService,
            CategoryReservedNames categoryReservedNames,
            UserAccountRepository userAccountRepository,
            AuditEventWriter auditEventWriter,
            Clock clock) {
        this.householdRepository = householdRepository;
        this.householdMembershipRepository = householdMembershipRepository;
        this.householdCategoryRepository = householdCategoryRepository;
        this.householdPermissionService = householdPermissionService;
        this.categoryCatalogService = categoryCatalogService;
        this.categoryReservedNames = categoryReservedNames;
        this.userAccountRepository = userAccountRepository;
        this.auditEventWriter = auditEventWriter;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public HouseholdCategoryList listForMember(UUID userId, UUID householdId) {
        requireActiveMember(userId, householdId);
        long count = householdCategoryRepository.countActiveByHouseholdId(householdId);
        List<HouseholdCategory> categories = householdCategoryRepository.findActiveByHouseholdId(householdId);
        int remaining = categoryCatalogService.remainingCustomCategorySlots(count);
        return new HouseholdCategoryList(categories, remaining);
    }

    @Transactional
    public HouseholdCategory create(UUID actorUserId, UUID householdId, String rawName) {
        Household household = householdRepository
                .findByIdForUpdate(householdId)
                .orElseThrow(ResourceNotFoundException::new);
        requireCategoryManage(actorUserId, household.getId());
        Household.assertActiveForMutation(household);
        String displayName = validateDisplayName(rawName);
        String normalized = CategoryNameNormalizer.normalizeKey(displayName);
        categoryReservedNames.assertNotReserved(displayName);

        long count = householdCategoryRepository.countActiveByHouseholdId(householdId);
        if (count >= CategoryCatalogService.MAX_CUSTOM_CATEGORIES_PER_HOUSEHOLD) {
            throw new ConflictException("Household custom category limit reached");
        }
        if (householdCategoryRepository.existsByHousehold_IdAndNameNormalizedAndStatus(
                householdId, normalized, HouseholdCategoryStatus.ACTIVE)) {
            throw new ConflictException("Category name already exists in this household");
        }

        Instant now = Instant.now(clock);
        HouseholdCategory category = HouseholdCategory.createActive(household, displayName, normalized, now);
        try {
            category = householdCategoryRepository.save(category);
        } catch (DataIntegrityViolationException ex) {
            if (DataIntegrityViolations.isHouseholdCategoryNameUniqueViolation(ex)) {
                throw new ConflictException("Category name already exists in this household");
            }
            throw ex;
        }
        appendAudit(actorUserId, household, category, "HOUSEHOLD_CATEGORY_CREATED");
        return category;
    }

    @Transactional
    public HouseholdCategory rename(UUID actorUserId, UUID householdId, UUID categoryId, String rawName) {
        Household household = householdRepository
                .findByIdForUpdate(householdId)
                .orElseThrow(ResourceNotFoundException::new);
        requireCategoryManage(actorUserId, household.getId());
        Household.assertActiveForMutation(household);

        HouseholdCategory category = householdCategoryRepository
                .findByIdAndHousehold_Id(categoryId, householdId)
                .orElseThrow(ResourceNotFoundException::new);
        if (category.getStatus() != HouseholdCategoryStatus.ACTIVE) {
            throw new ResourceNotFoundException();
        }

        String displayName = validateDisplayName(rawName);
        categoryReservedNames.assertNotReserved(displayName);
        String normalized = CategoryNameNormalizer.normalizeKey(displayName);
        if (normalized.equals(category.getNameNormalized())) {
            return category;
        }
        if (householdCategoryRepository.existsByHousehold_IdAndNameNormalizedAndStatus(
                householdId, normalized, HouseholdCategoryStatus.ACTIVE)) {
            throw new ConflictException("Category name already exists in this household");
        }

        Instant now = Instant.now(clock);
        category.rename(displayName, normalized, now);
        try {
            category = householdCategoryRepository.save(category);
        } catch (DataIntegrityViolationException ex) {
            if (DataIntegrityViolations.isHouseholdCategoryNameUniqueViolation(ex)) {
                throw new ConflictException("Category name already exists in this household");
            }
            throw ex;
        }
        appendAudit(actorUserId, household, category, "HOUSEHOLD_CATEGORY_RENAMED");
        return category;
    }

    @Transactional
    public void softDelete(UUID actorUserId, UUID householdId, UUID categoryId) {
        Household household = householdRepository
                .findByIdForUpdate(householdId)
                .orElseThrow(ResourceNotFoundException::new);
        requireCategoryManage(actorUserId, household.getId());
        Household.assertActiveForMutation(household);

        HouseholdCategory category = householdCategoryRepository
                .findByIdAndHousehold_Id(categoryId, householdId)
                .orElseThrow(ResourceNotFoundException::new);
        if (category.getStatus() != HouseholdCategoryStatus.ACTIVE) {
            throw new ResourceNotFoundException();
        }

        Instant now = Instant.now(clock);
        category.softDelete(now);
        householdCategoryRepository.save(category);
        appendAudit(actorUserId, household, category, "HOUSEHOLD_CATEGORY_DELETED");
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

    private void requireCategoryManage(UUID actorUserId, UUID householdId) {
        if (!householdPermissionService.hasPermission(actorUserId, householdId, HouseholdPermissionKey.CATEGORY_MANAGE)) {
            throw new AccessDeniedException("Category management is not allowed");
        }
    }

    private static String validateDisplayName(String rawName) {
        if (!CategoryNameNormalizer.isValidLength(rawName)) {
            throw new IllegalArgumentException("Invalid category name");
        }
        return CategoryNameNormalizer.displayName(rawName);
    }

    private void appendAudit(UUID actorUserId, Household household, HouseholdCategory category, String eventType) {
        UserAccount actor = userAccountRepository.findById(actorUserId).orElseThrow();
        auditEventWriter.append(new NewAuditEvent(
                eventType,
                "household_category",
                HouseholdAuditSupport.actor(actor),
                new com.finora.shared.audit.IdentitySnapshot(
                        category.getId().toString(), category.getName()),
                Optional.of(HouseholdAuditSupport.household(household)),
                true,
                Optional.empty()));
    }

    public record HouseholdCategoryList(List<HouseholdCategory> categories, int remainingCustomCategorySlots) {}
}