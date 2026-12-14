package com.finora.category;

public class GlobalCategoryMutationForbiddenException extends RuntimeException {

    public GlobalCategoryMutationForbiddenException() {
        super("Global categories are read-only");
    }
}