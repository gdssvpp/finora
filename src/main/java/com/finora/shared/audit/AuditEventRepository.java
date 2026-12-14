package com.finora.shared.audit;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

public interface AuditEventRepository extends Repository<AuditEvent, UUID> {

    AuditEvent save(AuditEvent event);

    Optional<AuditEvent> findById(UUID id);
}