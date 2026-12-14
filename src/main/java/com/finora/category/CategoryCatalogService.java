package com.finora.category;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CategoryCatalogService {

    public static final int MAX_CUSTOM_CATEGORIES_PER_HOUSEHOLD = 20;

    private final GlobalCategoryRepository globalCategoryRepository;

    public CategoryCatalogService(GlobalCategoryRepository globalCategoryRepository) {
        this.globalCategoryRepository = globalCategoryRepository;
    }

    /** Defaults shown on manual create/edit forms (excludes import-only `Sem Categoria`). */
    public List<GlobalCategory> listDefaultsForManualEntry() {
        return globalCategoryRepository.findByKindOrderByDisplayOrderAsc(GlobalCategoryKind.DEFAULT);
    }

    public GlobalCategory requireImportFallbackCategory() {
        return globalCategoryRepository.findByKindOrderByDisplayOrderAsc(GlobalCategoryKind.IMPORT_ONLY).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Import fallback category is missing"));
    }

    public int remainingCustomCategorySlots(long existingCustomCount) {
        long remaining = MAX_CUSTOM_CATEGORIES_PER_HOUSEHOLD - existingCustomCount;
        return (int) Math.max(0, remaining);
    }
}