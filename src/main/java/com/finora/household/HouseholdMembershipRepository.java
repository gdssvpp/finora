package com.finora.household;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HouseholdMembershipRepository extends JpaRepository<HouseholdMembership, UUID> {

    Optional<HouseholdMembership> findByHousehold_IdAndUserId(UUID householdId, UUID userId);

    @Query(
            """
            select m from HouseholdMembership m
            join fetch m.household h
            where m.userId = :userId and h.status = com.finora.household.HouseholdStatus.ACTIVE
            order by h.createdAt asc
            """)
    List<HouseholdMembership> findActiveHouseholdsForUser(@Param("userId") UUID userId);

    @Query(
            """
            select m from HouseholdMembership m
            join fetch m.household h
            where m.userId = :userId
              and (
                h.status = com.finora.household.HouseholdStatus.ACTIVE
                or (h.status = com.finora.household.HouseholdStatus.ARCHIVED
                    and h.archivedAt is not null and h.archivedAt > :archivedSince)
              )
            order by h.createdAt asc
            """)
    List<HouseholdMembership> findViewableHouseholdsForUser(
            @Param("userId") UUID userId, @Param("archivedSince") java.time.Instant archivedSince);

    @Query(
            """
            select count(m) from HouseholdMembership m
            join m.household h
            where m.userId = :userId and m.role = :role and h.status = com.finora.household.HouseholdStatus.ACTIVE
            """)
    long countActiveByUserIdAndRole(@Param("userId") UUID userId, @Param("role") HouseholdRole role);

    @Query(
            """
            select count(m) from HouseholdMembership m
            join m.household h
            where m.userId = :userId and h.status = com.finora.household.HouseholdStatus.ACTIVE
            """)
    long countActiveByUserId(@Param("userId") UUID userId);

    @Query(
            """
            select count(m) from HouseholdMembership m
            join m.household h
            where h.id = :householdId and h.status = com.finora.household.HouseholdStatus.ACTIVE
            """)
    long countActiveMembers(@Param("householdId") UUID householdId);

    @Query("select count(m) from HouseholdMembership m where m.household.id = :householdId")
    long countMembers(@Param("householdId") UUID householdId);
}