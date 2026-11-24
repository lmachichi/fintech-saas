
package com.appsaaas.fintech.categories.api.dto;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

import com.appsaaas.fintech.categories.domain.CategoryType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// ==========================================================
// 2. CREATE CATEGORY REQUEST
// ==========================================================

public record CreateCategoryRequest(

        // Le nom est obligatoire.
        @NotBlank(message = "Category name is required")

        // Maximum 100 caractères.
        @Size(
                max = 100,
                message = "Category name must not exceed 100 characters"
        )
        String name,

        // Le type est obligatoire.
        @NotNull(message = "Category type is required")
        CategoryType type

) {
}
