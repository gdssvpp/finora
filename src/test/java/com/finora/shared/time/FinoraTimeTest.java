package com.finora.shared.time;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;

class FinoraTimeTest {

    @Test
    void displayMapsInstantToSaoPauloWallTimeWithoutMutatingInstant() {
        Instant instant = Instant.parse("2026-03-10T15:30:00Z");
        Instant before = instant;

        ZonedDateTime displayed = FinoraTime.display(instant);

        assertEquals(ZoneId.of("America/Sao_Paulo"), displayed.getZone());
        assertEquals(LocalDateTime.of(2026, 3, 10, 12, 30, 0), displayed.toLocalDateTime());
        assertEquals(before, instant);
    }
}