package com.finora.household.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateHouseholdRequest {

    @NotBlank
    @Size(max = 80)
    private String name;

    public String name() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}