
package com.appsaaas.fintech.categories.application;

// Entité et type des catégories.
import com.appsaaas.fintech.categories.domain.Category;
import com.appsaaas.fintech.categories.domain.CategoryType;

// Repository des catégories.
import com.appsaaas.fintech.categories.infrastructure.CategoryRepository;

// Entité et repository des tenants.
import com.appsaaas.fintech.tenants.domain.Tenant;
import com.appsaaas.fintech.tenants.infrastructure.TenantRepository;

// Repository des transactions.
import com.appsaaas.fintech.transactions.infrastructure.TransactionRepository;

// Exceptions.
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;

// Spring.
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Java.
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Service responsable de la logique métier des catégories.
 */
@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TenantRepository tenantRepository;
    private final TransactionRepository transactionRepository;

    // Injection des dépendances par constructeur.
    public CategoryService(
            CategoryRepository categoryRepository,
            TenantRepository tenantRepository,
            TransactionRepository transactionRepository
    ) {
        this.categoryRepository = categoryRepository;
        this.tenantRepository = tenantRepository;
        this.transactionRepository = transactionRepository;
    }

    // ======================================================
    // 1. RÉCUPÉRER LES CATÉGORIES D'UN TENANT
    // ======================================================

    /**
     * Retourne les catégories système et personnelles.
     *
     * Les catégories désactivées sont également retournées
     * afin de permettre leur gestion et leur réactivation.
     */
    @Transactional(readOnly = true)
    public List<Category> getCategories(UUID tenantId) {

        // Vérifier que le tenant existe.
        ensureTenantExists(tenantId);

        // Récupérer les catégories système.
        List<Category> categories =
                new ArrayList<>(
                        categoryRepository.findAllByTenantIsNull()
                );

        // Récupérer les catégories personnelles du tenant.
        List<Category> tenantCategories =
                categoryRepository.findAllByTenant_Id(tenantId);

        // Combiner les deux listes.
        categories.addAll(tenantCategories);

        // Trier par type, puis par nom.
        categories.sort(
                Comparator.comparing(Category::getType)
                        .thenComparing(
                                Category::getName,
                                String.CASE_INSENSITIVE_ORDER
                        )
        );

        return categories;
    }

    // ======================================================
    // 2. CRÉER UNE CATÉGORIE PERSONNALISÉE
    // ======================================================

    public Category createCategory(
            UUID tenantId,
            String name,
            CategoryType type
    ) {

        // Vérifier que le tenant existe.
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Tenant not found")
                );

        // Nettoyer le nom.
        String normalizedName = normalizeName(name);

        // Vérifier les doublons personnels.
        boolean tenantCategoryExists =
                categoryRepository
                        .existsByTenant_IdAndNameIgnoreCaseAndType(
                                tenantId,
                                normalizedName,
                                type
                        );

        // Vérifier les doublons avec les catégories système.
        boolean systemCategoryExists =
                categoryRepository
                        .existsByTenantIsNullAndNameIgnoreCaseAndType(
                                normalizedName,
                                type
                        );

        if (tenantCategoryExists || systemCategoryExists) {
            throw new IllegalArgumentException(
                    "Une catégorie avec ce nom et ce type existe déjà."
            );
        }

        // Créer la catégorie personnelle.
        Category category = new Category(
                tenant,
                normalizedName,
                type
        );

        return categoryRepository.save(category);
    }

    // ======================================================
    // 3. MODIFIER UNE CATÉGORIE PERSONNALISÉE
    // ======================================================

    public Category updateCategory(
            UUID tenantId,
            UUID categoryId,
            String name,
            CategoryType type
    ) {

        // Rechercher uniquement une catégorie du tenant.
        Category category = findTenantCategory(tenantId, categoryId);

        // Nettoyer le nouveau nom.
        String normalizedName = normalizeName(name);

        // Vérifier si les informations sont réellement modifiées.
        boolean sameNameAndType =
                category.getName().equalsIgnoreCase(normalizedName)
                        && category.getType() == type;

        // Vérifier les doublons uniquement si nécessaire.
        if (!sameNameAndType) {

            boolean tenantCategoryExists =
                    categoryRepository
                            .existsByTenant_IdAndNameIgnoreCaseAndType(
                                    tenantId,
                                    normalizedName,
                                    type
                            );

            boolean systemCategoryExists =
                    categoryRepository
                            .existsByTenantIsNullAndNameIgnoreCaseAndType(
                                    normalizedName,
                                    type
                            );

            if (tenantCategoryExists || systemCategoryExists) {
                throw new IllegalArgumentException(
                        "Une catégorie avec ce nom et ce type existe déjà."
                );
            }
        }

        // Si le type change, vérifier les transactions existantes.
        boolean typeChanged = category.getType() != type;

        if (typeChanged && hasTransactions(tenantId, categoryId)) {
            throw new DataIntegrityViolationException(
                    "Impossible de changer le type d'une catégorie "
                            + "déjà utilisée par des transactions."
            );
        }

        // Modifier la catégorie.
        category.update(normalizedName, type);

        return categoryRepository.save(category);
    }

    // ======================================================
    // 4. DÉSACTIVER UNE CATÉGORIE
    // ======================================================

    public Category deactivateCategory(
            UUID tenantId,
            UUID categoryId
    ) {

        // Rechercher uniquement une catégorie personnelle.
        Category category = findTenantCategory(tenantId, categoryId);

        // Désactiver la catégorie.
        category.deactivate();

        return categoryRepository.save(category);
    }

    // ======================================================
    // 5. RÉACTIVER UNE CATÉGORIE
    // ======================================================

    public Category activateCategory(
            UUID tenantId,
            UUID categoryId
    ) {

        // Rechercher uniquement une catégorie personnelle.
        Category category = findTenantCategory(tenantId, categoryId);

        // Réactiver la catégorie.
        category.activate();

        return categoryRepository.save(category);
    }

    // ======================================================
    // 6. SUPPRIMER UNE CATÉGORIE PERSONNALISÉE
    // ======================================================

    public void deleteCategory(
            UUID tenantId,
            UUID categoryId
    ) {

        // Rechercher uniquement une catégorie personnelle.
        Category category = findTenantCategory(tenantId, categoryId);

        // Vérifier si elle est utilisée par des transactions.
        if (hasTransactions(tenantId, categoryId)) {
            throw new DataIntegrityViolationException(
                    "Impossible de supprimer cette catégorie : "
                            + "elle est utilisée par une ou plusieurs transactions."
            );
        }

        // Supprimer la catégorie.
        categoryRepository.delete(category);
    }

    // ======================================================
    // 7. MÉTHODES PRIVÉES UTILITAIRES
    // ======================================================

    /**
     * Vérifie que le tenant existe.
     */
    private void ensureTenantExists(UUID tenantId) {

        if (!tenantRepository.existsById(tenantId)) {
            throw new EntityNotFoundException("Tenant not found");
        }
    }

    /**
     * Recherche une catégorie appartenant au tenant.
     *
     * Les catégories système ne peuvent pas être modifiées
     * ou supprimées par cette méthode.
     */
    private Category findTenantCategory(
            UUID tenantId,
            UUID categoryId
    ) {

        return categoryRepository
                .findByIdAndTenant_Id(categoryId, tenantId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Category not found")
                );
    }

    /**
     * Vérifie si une catégorie est utilisée par une transaction.
     */
    private boolean hasTransactions(
            UUID tenantId,
            UUID categoryId
    ) {

        return transactionRepository
                .existsByTenant_IdAndCategory_Id(
                        tenantId,
                        categoryId
                );
    }

    /**
     * Nettoie le nom d'une catégorie.
     */
    private String normalizeName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom de la catégorie est obligatoire."
            );
        }

        String normalizedName = name.trim();

        if (normalizedName.length() > 100) {
            throw new IllegalArgumentException(
                    "Le nom de la catégorie ne peut pas dépasser 100 caractères."
            );
        }

        return normalizedName;
    }
}
