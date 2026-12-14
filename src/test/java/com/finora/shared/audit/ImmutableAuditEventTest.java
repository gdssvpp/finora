package com.finora.shared.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.finora.BaselineSpringBootTest;
import com.finora.shared.api.correlation.CorrelationIdHolder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@BaselineSpringBootTest
class ImmutableAuditEventTest {

    @Autowired
    private AuditEventWriter auditEventWriter;

    @Autowired
    private AuditEventRepository auditEventRepository;

    @Autowired
    private SnapshotJsonCodec snapshotJsonCodec;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager entityManager;

    @BeforeEach
    void createSubjectProbeTable() {
        jdbcTemplate.execute("DROP TABLE IF EXISTS audit_subject_probe");
        jdbcTemplate.execute(
                """
                CREATE TABLE audit_subject_probe (
                    id CHAR(36) NOT NULL PRIMARY KEY,
                    label VARCHAR(255) NOT NULL
                )
                """);
    }

    @AfterEach
    void clearCorrelation() {
        CorrelationIdHolder.clear();
    }

    @Test
    @Transactional
    void appendPersistsActorSubjectActionAndInstant() {
        CorrelationIdHolder.set("audit-test-correlation");

        IdentitySnapshot actor = new IdentitySnapshot("user-1", "Pablo");
        IdentitySnapshot subject = new IdentitySnapshot("expense-9", "Coffee");

        AuditEvent saved =
                auditEventWriter.append(new NewAuditEvent(
                        "EXPENSE_RECORDED",
                        "EXPENSE",
                        actor,
                        subject,
                        Optional.empty(),
                        false,
                        Optional.empty()));

        AuditEvent loaded = auditEventRepository.findById(saved.getId()).orElseThrow();
        assertEquals("EXPENSE_RECORDED", loaded.getAction());
        assertEquals("EXPENSE", loaded.getSubjectType());
        assertEquals(actor, snapshotJsonCodec.read(loaded.getActorSnapshotJson()));
        assertEquals(subject, snapshotJsonCodec.read(loaded.getSubjectSnapshotJson()));
        assertNotNull(loaded.getOccurredAt());
        assertEquals("audit-test-correlation", loaded.getCorrelationId());
    }

    @Test
    @Transactional
    void deleteThroughPersistenceIsRejected() {
        AuditEvent saved = auditEventWriter.append(sampleEvent(Optional.empty(), false));
        entityManager.flush();
        entityManager.clear();

        AuditEvent managed = entityManager.find(AuditEvent.class, saved.getId());

        assertThrows(AuditEventMutationForbiddenException.class, () -> entityManager.remove(managed));

        entityManager.clear();
        AuditEvent reloaded = entityManager.find(AuditEvent.class, saved.getId());
        assertNotNull(reloaded);
    }

    @Test
    @Transactional
    void eventRemainsAfterSubjectRowPurged() {
        UUID subjectId = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO audit_subject_probe (id, label) VALUES (?, ?)", subjectId.toString(), "Probe subject");

        IdentitySnapshot subject = new IdentitySnapshot(subjectId.toString(), "Probe subject");
        AuditEvent saved = auditEventWriter.append(sampleEvent(Optional.of(subject), false));

        jdbcTemplate.update("DELETE FROM audit_subject_probe WHERE id = ?", subjectId.toString());

        Integer remainingSubjects =
                jdbcTemplate.queryForObject("SELECT COUNT(*) FROM audit_subject_probe", Integer.class);
        assertEquals(0, remainingSubjects);

        AuditEvent loaded = auditEventRepository.findById(saved.getId()).orElseThrow();
        assertEquals(subject, snapshotJsonCodec.read(loaded.getSubjectSnapshotJson()));
    }

    @Test
    void householdScopedWithoutHouseholdSnapshotFails() {
        IdentitySnapshot actor = new IdentitySnapshot("user-1", "Pablo");
        IdentitySnapshot subject = new IdentitySnapshot("subject-1", "Subject");
        assertThrows(
                IllegalArgumentException.class,
                () -> auditEventWriter.append(new NewAuditEvent(
                        "TEST_ACTION",
                        "TEST_SUBJECT",
                        actor,
                        subject,
                        Optional.empty(),
                        true,
                        Optional.empty())));
    }

    @Test
    void detailMustNotContainSecrets() {
        assertThrows(
                IllegalArgumentException.class,
                () -> auditEventWriter.append(new NewAuditEvent(
                        "LOGIN",
                        "SESSION",
                        new IdentitySnapshot("u1", "User"),
                        new IdentitySnapshot("s1", "Session"),
                        Optional.empty(),
                        false,
                        Optional.of("password=leak"))));
    }

    @Test
    void actorSnapshotMustNotContainSecrets() {
        assertThrows(
                IllegalArgumentException.class,
                () -> auditEventWriter.append(new NewAuditEvent(
                        "LOGIN",
                        "SESSION",
                        new IdentitySnapshot("u1", "password=leak"),
                        new IdentitySnapshot("s1", "Session"),
                        Optional.empty(),
                        false,
                        Optional.empty())));
    }

    @Test
    void subjectSnapshotMustNotContainSecrets() {
        assertThrows(
                IllegalArgumentException.class,
                () -> auditEventWriter.append(new NewAuditEvent(
                        "LOGIN",
                        "SESSION",
                        new IdentitySnapshot("u1", "User"),
                        new IdentitySnapshot("s1", "refresh_token=abc"),
                        Optional.empty(),
                        false,
                        Optional.empty())));
    }

    @Test
    void detailWithPanOnlyIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> auditEventWriter.append(new NewAuditEvent(
                        "PAYMENT",
                        "CARD",
                        new IdentitySnapshot("u1", "User"),
                        new IdentitySnapshot("c1", "Card"),
                        Optional.empty(),
                        false,
                        Optional.of("4111111111111111"))));
    }

    @Test
    @Transactional
    void actionNameMayContainPasswordWordWithoutSecretValue() {
        AuditEvent saved = auditEventWriter.append(new NewAuditEvent(
                "USER_PASSWORD_CHANGED",
                "USER",
                new IdentitySnapshot("u1", "Pablo"),
                new IdentitySnapshot("u1", "Pablo"),
                Optional.empty(),
                false,
                Optional.empty()));
        assertNotNull(saved.getId());
        assertEquals("USER_PASSWORD_CHANGED", saved.getAction());
    }

    @Test
    void householdSnapshotMustNotContainSecrets() {
        assertThrows(
                IllegalArgumentException.class,
                () -> auditEventWriter.append(new NewAuditEvent(
                        "HOUSEHOLD_ACTION",
                        "HOUSEHOLD",
                        new IdentitySnapshot("u1", "User"),
                        new IdentitySnapshot("hh-1", "Home"),
                        Optional.of(new IdentitySnapshot("hh-1", "Bearer abcdefgh")),
                        true,
                        Optional.empty())));
    }

    @Test
    @Transactional
    void storedPayloadIsNotMarkedAnonymous() {
        AuditEvent saved = auditEventWriter.append(sampleEvent(Optional.empty(), false));
        AuditEvent loaded = auditEventRepository.findById(saved.getId()).orElseThrow();

        String blob = loaded.getActorSnapshotJson()
                + loaded.getSubjectSnapshotJson()
                + Optional.ofNullable(loaded.getDetailSnapshot()).orElse("");
        assertFalse(blob.toLowerCase().contains("anonymous"));
        assertTrue(loaded.getActorSnapshotJson().contains("\"label\""));
    }

    private static NewAuditEvent sampleEvent(Optional<IdentitySnapshot> subjectOverride, boolean householdScoped) {
        IdentitySnapshot actor = new IdentitySnapshot("user-1", "Pablo");
        IdentitySnapshot subject =
                subjectOverride.orElseGet(() -> new IdentitySnapshot("subject-1", "Subject"));
        Optional<IdentitySnapshot> household =
                householdScoped ? Optional.of(new IdentitySnapshot("hh-1", "Home")) : Optional.empty();
        return new NewAuditEvent(
                "TEST_ACTION",
                "TEST_SUBJECT",
                actor,
                subject,
                household,
                householdScoped,
                Optional.empty());
    }
}