package com.finora.category.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpsertHouseholdCategoryRequest(
        @NotBlank @Size(max = 128) String name) {}