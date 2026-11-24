
package com.appsaaas.fintech.categories.infrastructure;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

import com.appsaaas.fintech.categories.domain.Category;
import com.appsaaas.fintech.categories.domain.CategoryType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

// ==========================================================
// 2. CATEGORY REPOSITORY
// ==========================================================

public interface CategoryRepository
        extends JpaRepository<Category, UUID> {

    // Récupérer toutes les catégories système.
    List<Category> findAllByTenantIsNull();

    // Récupérer les catégories d'un tenant.
    List<Category> findAllByTenant_Id(UUID tenantId);

    // Vérifier si un nom existe déjà pour un tenant
    // et pour un type donné.
    boolean existsByTenant_IdAndNameIgnoreCaseAndType(
            UUID tenantId,
            String name,
            CategoryType type
    );

    // Vérifier si une catégorie système existe déjà.
    boolean existsByTenantIsNullAndNameIgnoreCaseAndType(
            String name,
            CategoryType type
    );


    // Rechercher une catégorie appartenant à un tenant précis.
    Optional<Category> findByIdAndTenant_Id(
            UUID categoryId,
            UUID tenantId
    );

    Optional<Category> findByIdAndTenantIsNull(
            UUID categoryId
    );



}
