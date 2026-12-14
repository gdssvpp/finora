package com.finora.household.web;

import jakarta.validation.constraints.NotBlank;

public class RedeemInvitationRequest {

    @NotBlank
    private String code;

    public String code() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}