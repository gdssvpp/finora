package com.finora.shared.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;

class CalendarDateConverterTest {

    private final CalendarDateConverter converter = new CalendarDateConverter();

    @Test
    void sqlDateRoundTripIgnoresJvmDefaultTimezone() {
        TimeZone previous = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Kiritimati"));
            LocalDate date = LocalDate.of(1990, 6, 20);
            String sqlDate = converter.convertToDatabaseColumn(date);
            assertThat(converter.convertToEntityAttribute(sqlDate)).isEqualTo(date);
        } finally {
            TimeZone.setDefault(previous);
        }
    }
}