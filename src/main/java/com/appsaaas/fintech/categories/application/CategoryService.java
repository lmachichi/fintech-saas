
package com.appsaaas.fintech.categories.application;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

import com.appsaaas.fintech.categories.domain.Category;
import com.appsaaas.fintech.categories.domain.CategoryType;
import com.appsaaas.fintech.categories.infrastructure.CategoryRepository;

import com.appsaaas.fintech.tenants.domain.Tenant;
import com.appsaaas.fintech.tenants.infrastructure.TenantRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// ==========================================================
// 2. CATEGORY SERVICE
// ==========================================================

@Service
@Transactional
public class CategoryService {

    // Repository des catégories.
    private final CategoryRepository categoryRepository;

    // Repository des tenants.
    private final TenantRepository tenantRepository;

    // Injection des dépendances par constructeur.
    public CategoryService(
            CategoryRepository categoryRepository,
            TenantRepository tenantRepository
    ) {
        this.categoryRepository = categoryRepository;
        this.tenantRepository = tenantRepository;
    }

    // ======================================================
    // 3. RÉCUPÉRER LES CATÉGORIES D'UN TENANT
    // ======================================================

    @Transactional(readOnly = true)
    public List<Category> getCategories(UUID tenantId) {

        // Récupérer les catégories système.
        List<Category> categories =
                new ArrayList<>(
                        categoryRepository.findAllByTenantIsNull()
                );

        // Récupérer les catégories personnalisées du tenant.
        List<Category> tenantCategories =
                categoryRepository.findAllByTenant_Id(tenantId);

        // Combiner les deux listes.
        categories.addAll(tenantCategories);

        return categories;
    }

    // ======================================================
    // 4. CRÉER UNE CATÉGORIE PERSONNALISÉE
    // ======================================================

    public Category createCategory(
            UUID tenantId,
            String name,
            CategoryType type
    ) {

        // Vérifier que le tenant existe.
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "Tenant not found"
                        )
                );

        // Nettoyer le nom de la catégorie.
        String normalizedName = name.trim();

        // Vérifier si la catégorie existe déjà.
        boolean alreadyExists =
                categoryRepository
                        .existsByTenant_IdAndNameIgnoreCaseAndType(
                                tenantId,
                                normalizedName,
                                type
                        );

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "Category already exists"
            );
        }

        // Créer la catégorie avec son tenant.
        Category category = new Category(
                tenant,
                normalizedName,
                type
        );

        // Enregistrer dans MySQL.
        return categoryRepository.save(category);
    }


    // ======================================================
    // 5. MODIFIER UNE CATÉGORIE PERSONNALISÉE
    // ======================================================

    public Category updateCategory(
            UUID tenantId,
            UUID categoryId,
            String name,
            CategoryType type
    ) {

        // 1. Rechercher une catégorie appartenant au tenant.
        Category category = categoryRepository
                .findByIdAndTenant_Id(categoryId, tenantId)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "Category not found"
                        )
                );

        // 2. Nettoyer le nouveau nom.
        String normalizedName = name.trim();

        // 3. Vérifier les doublons.
        boolean alreadyExists =
                categoryRepository
                        .existsByTenant_IdAndNameIgnoreCaseAndType(
                                tenantId,
                                normalizedName,
                                type
                        );

        // 4. Autoriser le même nom si c'est la catégorie actuelle.
        if (alreadyExists
                && !(category.getName().equalsIgnoreCase(normalizedName)
                && category.getType() == type)) {

            throw new IllegalArgumentException(
                    "Category already exists"
            );
        }

        // 5. Modifier les informations.
        category.update(normalizedName, type);

        // 6. Enregistrer les modifications.
        return categoryRepository.save(category);
    }

    // Désactiver une catégorie appartenant au tenant.
    public Category deactivateCategory(UUID tenantId, UUID categoryId) {

        Category category = categoryRepository
                .findByIdAndTenant_Id(categoryId, tenantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));

        category.deactivate();

        return categoryRepository.save(category);
    }

    // Réactiver une catégorie appartenant au tenant.
    public Category activateCategory(UUID tenantId, UUID categoryId) {

        Category category = categoryRepository
                .findByIdAndTenant_Id(categoryId, tenantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));

        category.activate();

        return categoryRepository.save(category);
    }

}
