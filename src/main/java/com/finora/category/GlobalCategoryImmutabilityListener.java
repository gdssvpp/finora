package com.finora.category;

import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;

class GlobalCategoryImmutabilityListener {

    @PreUpdate
    @PreRemove
    void rejectMutation(GlobalCategory category) {
        throw new GlobalCategoryMutationForbiddenException();
    }
}