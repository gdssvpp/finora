package com.finora.category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HouseholdCategoryRepository extends JpaRepository<HouseholdCategory, UUID> {

    @Query(
            """
            select c from HouseholdCategory c
            where c.household.id = :householdId and c.status = com.finora.category.HouseholdCategoryStatus.ACTIVE
            order by c.name asc
            """)
    List<HouseholdCategory> findActiveByHouseholdId(@Param("householdId") UUID householdId);

    @Query(
            """
            select count(c) from HouseholdCategory c
            where c.household.id = :householdId and c.status = com.finora.category.HouseholdCategoryStatus.ACTIVE
            """)
    long countActiveByHouseholdId(@Param("householdId") UUID householdId);

    Optional<HouseholdCategory> findByIdAndHousehold_Id(UUID id, UUID householdId);

    boolean existsByHousehold_IdAndNameNormalizedAndStatus(
            UUID householdId, String nameNormalized, HouseholdCategoryStatus status);
}