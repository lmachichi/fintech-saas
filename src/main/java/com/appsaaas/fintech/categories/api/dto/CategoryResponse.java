
package com.appsaaas.fintech.categories.api.dto;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

import com.appsaaas.fintech.categories.domain.CategoryType;

import java.time.LocalDateTime;
import java.util.UUID;

// ==========================================================
// 2. CATEGORY RESPONSE
// ==========================================================

public record CategoryResponse(

        // Identifiant unique.
        UUID id,

        // Nom de la catégorie.
        String name,

        // Type : INCOME ou EXPENSE.
        CategoryType type,

        // Indique si la catégorie est active.
        boolean active,

        // Indique si la catégorie appartient au système.
        boolean system,

        // Date de création.
        LocalDateTime createdAt

) {
}
