package com.finora.household;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberPermissionOverrideRepository extends JpaRepository<MemberPermissionOverride, UUID> {

    List<MemberPermissionOverride> findByMembershipId(UUID membershipId);

    Optional<MemberPermissionOverride> findByMembershipIdAndPermissionKey(
            UUID membershipId, HouseholdPermissionKey permissionKey);
}