package com.appsaaas.fintech.budgets.infrastructure;

import com.appsaaas.fintech.budgets.domain.Budget;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Accès aux budgets enregistrés en base de données. */
public interface BudgetRepository extends JpaRepository<Budget, UUID> {

    // Liste les budgets du tenant et charge leur catégorie.
    @EntityGraph(attributePaths = "category")
    List<Budget> findAllByTenant_IdOrderByMonthDesc(UUID tenantId);

    // Recherche un budget en vérifiant aussi son tenant propriétaire.
    @EntityGraph(attributePaths = "category")
    Optional<Budget> findByIdAndTenant_Id(UUID id, UUID tenantId);

    // Vérifie qu'un budget n'existe pas déjà pour ce tenant,
    // cette catégorie et ce mois.
    boolean existsByTenant_IdAndCategory_IdAndMonth(
            UUID tenantId,
            UUID categoryId,
            LocalDate month
    );
}
