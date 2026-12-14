package com.finora.household.web;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class TransferOwnershipRequest {

    @NotNull
    private UUID targetUserId;

    public UUID targetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(UUID targetUserId) {
        this.targetUserId = targetUserId;
    }
}