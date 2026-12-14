package com.finora.household;

import com.finora.shared.audit.AuditEvent;
import com.finora.shared.audit.AuditEventRepository;
import com.finora.shared.audit.IdentitySnapshot;
import com.finora.shared.audit.SnapshotJsonCodec;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HouseholdAuditQueryService {

    private final HouseholdPermissionService householdPermissionService;
    private final AuditEventRepository auditEventRepository;
    private final SnapshotJsonCodec snapshotJsonCodec;

    public HouseholdAuditQueryService(
            HouseholdPermissionService householdPermissionService,
            AuditEventRepository auditEventRepository,
            SnapshotJsonCodec snapshotJsonCodec) {
        this.householdPermissionService = householdPermissionService;
        this.auditEventRepository = auditEventRepository;
        this.snapshotJsonCodec = snapshotJsonCodec;
    }

    @Transactional(readOnly = true)
    public List<HouseholdAuditEventView> listForHousehold(UUID userId, UUID householdId) {
        if (!householdPermissionService.canViewAuditTrail(userId, householdId)) {
            throw new AccessDeniedException("Audit trail access denied");
        }
        String pattern = "%\"id\":\"" + householdId + "\"%";
        return auditEventRepository.findByHouseholdSnapshotIdPattern(pattern).stream()
                .map(this::toView)
                .toList();
    }

    private HouseholdAuditEventView toView(AuditEvent event) {
        IdentitySnapshot actor = snapshotJsonCodec.read(event.getActorSnapshotJson());
        IdentitySnapshot subject = snapshotJsonCodec.read(event.getSubjectSnapshotJson());
        return new HouseholdAuditEventView(
                event.getId(),
                event.getAction(),
                event.getSubjectType(),
                actor.id(),
                actor.label(),
                subject.id(),
                subject.label(),
                event.getOccurredAt(),
                event.getDetailSnapshot());
    }

    public record HouseholdAuditEventView(
            UUID id,
            String action,
            String subjectType,
            String actorId,
            String actorLabel,
            String subjectId,
            String subjectLabel,
            Instant occurredAt,
            String detailSnapshot) {}
}