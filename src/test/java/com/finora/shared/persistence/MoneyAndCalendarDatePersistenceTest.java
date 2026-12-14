package com.finora.shared.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.finora.BaselineSpringBootTest;
import com.finora.shared.money.Money;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@BaselineSpringBootTest
class MoneyAndCalendarDatePersistenceTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager entityManager;

    @BeforeEach
    void createProbeTable() {
        jdbcTemplate.execute("DROP TABLE IF EXISTS invariants_probe");
        jdbcTemplate.execute(
                """
                CREATE TABLE invariants_probe (
                    id BIGINT PRIMARY KEY,
                    amount DECIMAL(19, 9),
                    due_date DATE NOT NULL
                )
                """);
    }

    @Test
    @Transactional
    void moneyAndDateOnlyValuesRoundTrip() {
        Money amount = Money.of("0.10");
        LocalDate dueDate = LocalDate.of(2026, 3, 10);
        entityManager.persist(new InvariantsProbeEntity(1L, amount, dueDate));
        entityManager.flush();
        entityManager.clear();

        InvariantsProbeEntity loaded = entityManager.find(InvariantsProbeEntity.class, 1L);
        assertEquals(Money.of("0.10"), loaded.getAmount());

        LocalDate fromJdbc = jdbcTemplate.queryForObject(
                "SELECT due_date FROM invariants_probe WHERE id = ?", LocalDate.class, 1L);
        assertEquals(dueDate, fromJdbc);
        assertEquals(dueDate, loaded.getDueDate());

        String dateAsText = jdbcTemplate.queryForObject(
                "SELECT CAST(due_date AS VARCHAR) FROM invariants_probe WHERE id = ?", String.class, 1L);
        assertEquals("2026-03-10", dateAsText);
    }
}