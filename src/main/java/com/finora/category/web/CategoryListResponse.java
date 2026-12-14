package com.finora.category.web;

import java.util.List;

public record CategoryListResponse(List<CategoryResponse> defaults, int remainingCustomCategorySlots) {}