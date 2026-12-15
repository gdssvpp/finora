package com.finora.shared.persistence;

import org.springframework.dao.DataIntegrityViolationException;

public final class DataIntegrityViolations {

    private DataIntegrityViolations() {}

    public static boolean isAppUserEmailNormalizedUniqueViolation(DataIntegrityViolationException ex) {
        String message = ex.getMostSpecificCause().getMessage();
        if (message == null) {
            return false;
        }
        String lower = message.toLowerCase();
        return lower.contains("email_normalized") || lower.contains("uk_app_user_email_normalized");
    }

    public static boolean isHouseholdCategoryNameUniqueViolation(DataIntegrityViolationException ex) {
        String message = ex.getMostSpecificCause().getMessage();
        if (message == null) {
            return false;
        }
        String lower = message.toLowerCase();
        return lower.contains("uk_household_category_name") || lower.contains("name_normalized");
    }
}