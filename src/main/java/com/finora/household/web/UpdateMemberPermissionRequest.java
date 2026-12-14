package com.finora.household.web;

import com.finora.household.HouseholdPermissionKey;
import jakarta.validation.constraints.NotNull;

public class UpdateMemberPermissionRequest {

    @NotNull
    private HouseholdPermissionKey permission;

    private boolean granted;

    public HouseholdPermissionKey permission() {
        return permission;
    }

    public void setPermission(HouseholdPermissionKey permission) {
        this.permission = permission;
    }

    public boolean granted() {
        return granted;
    }

    public void setGranted(boolean granted) {
        this.granted = granted;
    }
}