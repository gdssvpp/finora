package com.finora.shared.audit;

import com.finora.shared.api.correlation.CorrelationIdHolder;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditEventWriter {

    private static final Pattern CREDENTIAL_ASSIGNMENT = Pattern.compile(
            "(?i)(password\\s*[:=]|refresh[_\\s-]?token\\s*[:=]|access[_\\s-]?token\\s*[:=]|cookie[_\\s-]?secret\\s*[:=]|cvv\\s*[:=]|card[_\\s-]?number\\s*[:=])");

    private static final Pattern BEARER_TOKEN = Pattern.compile("(?i)bearer\\s+\\S{8,}");

    private static final Pattern FULL_PAN = Pattern.compile("\\d{13,19}");

    private final AuditEventRepository repository;
    private final SnapshotJsonCodec snapshotJsonCodec;
    private final Clock clock;

    public AuditEventWriter(AuditEventRepository repository, SnapshotJsonCodec snapshotJsonCodec, Clock clock) {
        this.repository = repository;
        this.snapshotJsonCodec = snapshotJsonCodec;
        this.clock = clock;
    }

    @Transactional
    public AuditEvent append(NewAuditEvent command) {
        if (command.householdScoped() && command.householdSnapshot().isEmpty()) {
            throw new IllegalArgumentException("Household-scoped audit requires a household snapshot");
        }
        String actorSnapshotJson = snapshotJsonCodec.write(command.actorSnapshot());
        String subjectSnapshotJson = snapshotJsonCodec.write(command.subjectSnapshot());
        String householdSnapshotJson =
                command.householdSnapshot().map(snapshotJsonCodec::write).orElse(null);
        rejectSecretsInPayload(
                command.detailSnapshot().orElse(""),
                actorSnapshotJson,
                subjectSnapshotJson,
                householdSnapshotJson);

        String correlationId = CorrelationIdHolder.get();

        AuditEvent event =
                AuditEvent.create(
                        command.action(),
                        command.subjectType(),
                        actorSnapshotJson,
                        householdSnapshotJson,
                        subjectSnapshotJson,
                        command.detailSnapshot().orElse(null),
                        Instant.now(clock),
                        correlationId);

        return repository.save(event);
    }

    private static void rejectSecretsInPayload(
            String detailSnapshot, String actorSnapshotJson, String subjectSnapshotJson, String householdSnapshotJson) {
        Stream.of(detailSnapshot, actorSnapshotJson, subjectSnapshotJson, householdSnapshotJson)
                .flatMap(value -> value == null || value.isBlank() ? Stream.empty() : Stream.of(value))
                .forEach(AuditEventWriter::rejectIfForbiddenPayload);
    }

    private static void rejectIfForbiddenPayload(String payload) {
        if (CREDENTIAL_ASSIGNMENT.matcher(payload).find()
                || BEARER_TOKEN.matcher(payload).find()
                || FULL_PAN.matcher(payload).find()) {
            throw new IllegalArgumentException("Audit payload must not contain secrets");
        }
    }
}