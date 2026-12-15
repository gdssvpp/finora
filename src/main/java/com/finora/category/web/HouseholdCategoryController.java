package com.finora.category.web;

import com.finora.category.HouseholdCategory;
import com.finora.category.HouseholdCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(
        path = "/api/v1/households/{householdId}/categories",
        produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Household categories")
public class HouseholdCategoryController {

    private final HouseholdCategoryService householdCategoryService;

    public HouseholdCategoryController(HouseholdCategoryService householdCategoryService) {
        this.householdCategoryService = householdCategoryService;
    }

    @GetMapping
    @Operation(summary = "List custom categories for a household")
    public HouseholdCategoryListResponse list(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID householdId) {
        HouseholdCategoryService.HouseholdCategoryList list =
                householdCategoryService.listForMember(userId(jwt), householdId);
        return new HouseholdCategoryListResponse(
                list.categories().stream().map(HouseholdCategoryController::toResponse).toList(),
                list.remainingCustomCategorySlots());
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a household custom category")
    public HouseholdCategoryResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID householdId,
            @Valid @RequestBody UpsertHouseholdCategoryRequest request) {
        return toResponse(householdCategoryService.create(userId(jwt), householdId, request.name()));
    }

    @PutMapping(path = "/{categoryId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Rename a household custom category")
    public HouseholdCategoryResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID householdId,
            @PathVariable UUID categoryId,
            @Valid @RequestBody UpsertHouseholdCategoryRequest request) {
        return toResponse(householdCategoryService.rename(userId(jwt), householdId, categoryId, request.name()));
    }

    @DeleteMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete a household custom category")
    public void delete(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID householdId, @PathVariable UUID categoryId) {
        householdCategoryService.softDelete(userId(jwt), householdId, categoryId);
    }

    private static HouseholdCategoryResponse toResponse(HouseholdCategory category) {
        return new HouseholdCategoryResponse(
                category.getId(), category.getName(), category.getCreatedAt(), category.getUpdatedAt());
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}