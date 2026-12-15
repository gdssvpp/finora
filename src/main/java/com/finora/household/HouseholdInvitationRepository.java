package com.finora.household;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HouseholdInvitationRepository extends JpaRepository<HouseholdInvitation, UUID> {

    Optional<HouseholdInvitation> findByCodeHash(String codeHash);

    List<HouseholdInvitation> findByHouseholdIdAndCancelledAtIsNull(UUID householdId);
}