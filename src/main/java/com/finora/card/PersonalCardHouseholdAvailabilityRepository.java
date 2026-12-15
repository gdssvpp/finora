package com.finora.card;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PersonalCardHouseholdAvailabilityRepository
        extends JpaRepository<PersonalCardHouseholdAvailability, PersonalCardHouseholdAvailability.Key> {

    @Query(
            """
            select a from PersonalCardHouseholdAvailability a
            join fetch a.personalCard
            where a.householdId = :householdId
            order by a.createdAt asc
            """)
    List<PersonalCardHouseholdAvailability> findByHouseholdId(@Param("householdId") UUID householdId);

    Optional<PersonalCardHouseholdAvailability> findByPersonalCardIdAndHouseholdId(UUID personalCardId, UUID householdId);

    boolean existsByPersonalCardIdAndHouseholdId(UUID personalCardId, UUID householdId);
}