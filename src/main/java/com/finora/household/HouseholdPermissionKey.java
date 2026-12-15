package com.finora.household;

public enum HouseholdPermissionKey {
    EXPENSE_MANAGE,
    PAYMENT_CREATE_READ,
    CATEGORY_MANAGE,
    CARD_MANAGE,
    AUDIT_VIEW,
    MEMBER_MANAGE;

    public boolean ownerMayChangeForMember() {
        return switch (this) {
            case EXPENSE_MANAGE, PAYMENT_CREATE_READ, CATEGORY_MANAGE, CARD_MANAGE, AUDIT_VIEW, MEMBER_MANAGE -> true;
        };
    }

    public boolean memberDefaultGranted() {
        return switch (this) {
            case EXPENSE_MANAGE, PAYMENT_CREATE_READ -> true;
            case CATEGORY_MANAGE, CARD_MANAGE, AUDIT_VIEW, MEMBER_MANAGE -> false;
        };
    }
}