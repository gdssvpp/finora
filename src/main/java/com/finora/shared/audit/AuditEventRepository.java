package com.finora.shared.audit;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditEventRepository extends JpaRepository<AuditEvent, UUID> {

    @Query(
            """
            select e from AuditEvent e
            where e.householdSnapshotJson like :householdSnapshotIdPattern
            order by e.occurredAt desc
            """)
    List<AuditEvent> findByHouseholdSnapshotIdPattern(@Param("householdSnapshotIdPattern") String pattern);
}