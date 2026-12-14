package com.finora.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.finora.BaselineSpringBootTest;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@BaselineSpringBootTest
class UtcInstantRoundTripTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager entityManager;

    @BeforeEach
    void createProbeTable() {
        jdbcTemplate.execute(
                """
                CREATE TABLE IF NOT EXISTS utc_instant_probe (
                    id BIGINT PRIMARY KEY,
                    occurred_at TIMESTAMP(6) NOT NULL
                )
                """);
    }

    @Test
    @Transactional
    void persistedInstantIsStoredAsUtcWallTime() {
        Instant original = Instant.parse("2026-03-10T15:30:00Z");
        entityManager.persist(new UtcInstantProbeEntity(1L, original));
        entityManager.flush();

        String wallTimeInColumn = jdbcTemplate.queryForObject(
                "SELECT CAST(occurred_at AS VARCHAR) FROM utc_instant_probe WHERE id = ?", String.class, 1L);
        assertEquals("2026-03-10 15:30:00", wallTimeInColumn);

        Instant fromJdbc = jdbcTemplate.queryForObject(
                "SELECT occurred_at FROM utc_instant_probe WHERE id = ?",
                (rs, rowNum) -> rs.getObject(1, Instant.class),
                1L);
        assertEquals(original, fromJdbc);
        assertEquals(
                LocalDateTime.of(2026, 3, 10, 15, 30, 0),
                LocalDateTime.ofInstant(fromJdbc, ZoneOffset.UTC));

        entityManager.clear();
        UtcInstantProbeEntity loaded = entityManager.find(UtcInstantProbeEntity.class, 1L);
        assertNotNull(loaded);
        assertEquals(original, loaded.getOccurredAt());
    }

    @Test
    @Transactional
    void persistedInstantUnchangedWhenJvmDefaultZoneChanges() {
        Instant original = Instant.parse("2026-03-10T15:30:00Z");
        entityManager.persist(new UtcInstantProbeEntity(2L, original));
        entityManager.flush();
        entityManager.clear();

        TimeZone previous = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Kiritimati"));
            UtcInstantProbeEntity loaded = entityManager.find(UtcInstantProbeEntity.class, 2L);
            assertNotNull(loaded);
            assertEquals(original, loaded.getOccurredAt());

            String wallTimeInColumn = jdbcTemplate.queryForObject(
                    "SELECT CAST(occurred_at AS VARCHAR) FROM utc_instant_probe WHERE id = ?",
                    String.class,
                    2L);
            assertEquals("2026-03-10 15:30:00", wallTimeInColumn);
        } finally {
            TimeZone.setDefault(previous);
        }
    }
}