package com.finora.category.web;

import java.time.Instant;
import java.util.UUID;

public record HouseholdCategoryResponse(UUID id, String name, Instant createdAt, Instant updatedAt) {}