package com.finora;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;

@BaselineSpringBootTest
class FinoraApplicationTests {

    @Autowired
    private Environment environment;

    @Autowired
    private Flyway flyway;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void contextLoadsWithFlywayOwningSchema() {
        assertEquals("none", environment.getProperty("spring.jpa.hibernate.ddl-auto"));
        assertEquals("UTC", environment.getProperty("spring.jpa.properties.hibernate.jdbc.time_zone"));
        assertNotNull(flyway.info().current());
        assertEquals("11", flyway.info().current().getVersion().toString());
        Integer flywayTables = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE LOWER(TABLE_NAME) = 'flyway_schema_history'",
                Integer.class);
        assertEquals(1, flywayTables);
    }

    @Test
    void requiredCapabilitiesArePresent() {
        assertDoesNotThrow(() -> Class.forName("jakarta.validation.Validator"));
        assertDoesNotThrow(() -> Class.forName("org.springframework.boot.actuate.endpoint.annotation.Endpoint"));
        assertDoesNotThrow(() -> Class.forName("org.flywaydb.core.Flyway"));
        assertDoesNotThrow(() -> Class.forName("org.springdoc.core.properties.SpringDocConfigProperties"));
        assertTrue(environment.getProperty("spring.flyway.enabled", Boolean.class, true));
    }
}
