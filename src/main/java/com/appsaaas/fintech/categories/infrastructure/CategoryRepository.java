
package com.appsaaas.fintech.categories.infrastructure;

import com.appsaaas.fintech.categories.domain.Category;
import com.appsaaas.fintech.categories.domain.CategoryType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository responsable de l'accès aux catégories dans MySQL.
 */
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    // Récupérer toutes les catégories système.
    List<Category> findAllByTenantIsNull();

    // Récupérer toutes les catégories personnelles d'un tenant.
    List<Category> findAllByTenant_Id(UUID tenantId);

    // Vérifier si une catégorie personnelle existe déjà
    // pour un tenant, un nom et un type donnés.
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

    // Rechercher une catégorie système.
    Optional<Category> findByIdAndTenantIsNull(UUID categoryId);
}
