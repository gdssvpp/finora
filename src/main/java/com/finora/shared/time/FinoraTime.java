package com.finora.shared.time;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public final class FinoraTime {

    public static final ZoneId DISPLAY_ZONE = ZoneId.of("America/Sao_Paulo");

    private FinoraTime() {}

    public static ZonedDateTime display(Instant instant) {
        return instant.atZone(DISPLAY_ZONE);
    }
}