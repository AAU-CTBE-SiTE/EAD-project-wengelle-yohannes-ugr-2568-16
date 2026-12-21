package com.site.category_service.dto;

import com.site.category_service.model.Category;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        boolean isDefault
) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.isDefault()
        );
    }
}