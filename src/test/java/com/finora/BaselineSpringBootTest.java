package com.finora;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest
@TestPropertySource(
        properties = {
            "spring.config.import=optional:classpath:absent.finora.env[.properties]",
            "spring.datasource.url=jdbc:h2:mem:finora;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE;TIME ZONE=UTC",
            "spring.datasource.username=sa",
            "spring.datasource.password=",
            "spring.datasource.driver-class-name=org.h2.Driver",
            "spring.jpa.hibernate.ddl-auto=none",
            "spring.jpa.properties.hibernate.jdbc.time_zone=UTC",
            "spring.flyway.enabled=true",
            "spring.flyway.locations=classpath:db/migration",
            "finora.jwt.secret=test-jwt-secret-at-least-32-chars",
            "finora.jwt.issuer=finora-test",
            "finora.jwt.audience=finora-test-api",
            "finora.auth.refresh-cookie-name=finora_refresh",
            "finora.auth.refresh-cookie-secure=false",
            "finora.auth.mobile-client-header=X-Finora-Client",
            "finora.auth.mobile-client-value=mobile",
            "finora.auth.mobile-refresh-header=X-Finora-Refresh-Token",
            "finora.auth.csrf-cookie-name=finora_csrf",
            "finora.auth.csrf-header-name=X-Finora-Csrf"
        })
public @interface BaselineSpringBootTest {}
