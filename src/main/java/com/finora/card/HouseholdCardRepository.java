package com.finora.card;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HouseholdCardRepository extends JpaRepository<HouseholdCard, UUID> {

    List<HouseholdCard> findByHousehold_IdAndStatusNotOrderByCreatedAtAsc(UUID householdId, PersonalCardStatus status);

    Optional<HouseholdCard> findByIdAndHousehold_Id(UUID id, UUID householdId);
}