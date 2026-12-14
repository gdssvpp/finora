package com.finora.identity;

import com.finora.shared.time.FinoraTime;
import java.time.Clock;
import java.time.LocalDate;

public final class BirthDateRules {

    private BirthDateRules() {}

    public static boolean isValid(LocalDate birthDate, Clock clock) {
        if (birthDate == null) {
            return true;
        }
        LocalDate registrationDay = LocalDate.now(clock.withZone(FinoraTime.DISPLAY_ZONE));
        LocalDate fifthBirthdayLatest = registrationDay.minusYears(5);
        return !birthDate.isAfter(registrationDay) && !birthDate.isAfter(fifthBirthdayLatest);
    }
}