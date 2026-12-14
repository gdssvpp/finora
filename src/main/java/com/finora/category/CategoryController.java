package com.finora.category;

import com.finora.category.web.CategoryListResponse;
import com.finora.category.web.CategoryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/categories", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Categories")
public class CategoryController {

    private final CategoryCatalogService catalogService;

    public CategoryController(CategoryCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(
            summary = "List global default categories",
            description =
                    "Returns the shared default catalog for manual expense entry. Household membership enforcement is added with household APIs (TASK-010+).")
    public CategoryListResponse listForManualEntry() {
        List<CategoryResponse> items = catalogService.listDefaultsForManualEntry().stream()
                .map(category -> new CategoryResponse(
                        category.getId().toString(), category.getName(), category.getDisplayOrder()))
                .toList();
        int remainingCustomSlots = catalogService.remainingCustomCategorySlots(0);
        return new CategoryListResponse(items, remainingCustomSlots);
    }
}