package com.finora.category;

import com.finora.shared.api.error.ConflictException;
import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class CategoryReservedNames {

    private final Set<String> reservedNormalizedNames;

    public CategoryReservedNames(GlobalCategoryRepository globalCategoryRepository) {
        Set<String> names = new HashSet<>();
        globalCategoryRepository.findAll().forEach(category -> names.add(CategoryNameNormalizer.normalizeKey(category.getName())));
        this.reservedNormalizedNames = Set.copyOf(names);
    }

    public void assertNotReserved(String rawName) {
        String key = CategoryNameNormalizer.normalizeKey(rawName);
        if (reservedNormalizedNames.contains(key)) {
            throw new ConflictException("Category name is reserved");
        }
    }
}