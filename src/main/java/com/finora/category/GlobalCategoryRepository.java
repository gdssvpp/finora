package com.finora.category;

import java.util.List;
import java.util.UUID;
import org.springframework.data.repository.ListCrudRepository;

public interface GlobalCategoryRepository extends ListCrudRepository<GlobalCategory, UUID> {

    List<GlobalCategory> findByKindOrderByDisplayOrderAsc(GlobalCategoryKind kind);

    long countByKind(GlobalCategoryKind kind);
}