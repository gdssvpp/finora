package com.finora.category.web;

import java.util.List;

public record HouseholdCategoryListResponse(List<HouseholdCategoryResponse> items, int remainingCustomCategorySlots) {}