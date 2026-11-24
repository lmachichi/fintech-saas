
package com.appsaaas.fintech.categories.infrastructure;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

import com.appsaaas.fintech.categories.domain.Category;
import com.appsaaas.fintech.categories.domain.CategoryType;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// ==========================================================
// 2. SYSTEM CATEGORY INITIALIZER
// ==========================================================

@Component
public class SystemCategoryInitializer implements CommandLineRunner {

    // Repository des catégories.
    private final CategoryRepository categoryRepository;

    // Injection du Repository.
    public SystemCategoryInitializer(
            CategoryRepository categoryRepository
    ) {
        this.categoryRepository = categoryRepository;
    }

    // ======================================================
    // 3. INITIALISATION AU DÉMARRAGE
    // ======================================================

    @Override
    @Transactional
    public void run(String... args) {

        // Liste des catégories prédéfinies.
        List<Category> systemCategories = List.of(

                // ------------------------------
                // CATÉGORIES DE REVENUS
                // ------------------------------

                new Category(null, "Salaire", CategoryType.INCOME),
                new Category(null, "Commerce", CategoryType.INCOME),
                new Category(null, "Investissement", CategoryType.INCOME),
                new Category(null, "Autres revenus", CategoryType.INCOME),

                // ------------------------------
                // CATÉGORIES DE DÉPENSES
                // ------------------------------

                new Category(null, "Alimentation", CategoryType.EXPENSE),
                new Category(null, "Transport", CategoryType.EXPENSE),
                new Category(null, "Logement", CategoryType.EXPENSE),
                new Category(null, "Santé", CategoryType.EXPENSE),
                new Category(null, "Éducation", CategoryType.EXPENSE),
                new Category(null, "Loisirs", CategoryType.EXPENSE),
                new Category(null, "Factures", CategoryType.EXPENSE),
                new Category(null, "Autres dépenses", CategoryType.EXPENSE)
        );

        // Parcourir les catégories prédéfinies.
        for (Category category : systemCategories) {

            // Vérifier si la catégorie existe déjà.
            boolean exists =
                    categoryRepository
                            .existsByTenantIsNullAndNameIgnoreCaseAndType(
                                    category.getName(),
                                    category.getType()
                            );

            // Enregistrer uniquement si elle n'existe pas.
            if (!exists) {
                categoryRepository.save(category);
            }
        }
    }
}
