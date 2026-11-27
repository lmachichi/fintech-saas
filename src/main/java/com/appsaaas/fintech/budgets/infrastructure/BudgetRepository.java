
package com.appsaaas.fintech.budgets.infrastructure;

import com.appsaaas.fintech.budgets.domain.Budget;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BudgetRepository extends JpaRepository<Budget, UUID> {

    // Récupérer les budgets d'un tenant,
    // du mois le plus récent au plus ancien.
    @EntityGraph(attributePaths = {"account", "category"})
    List<Budget> findAllByTenant_IdOrderByMonthDesc(UUID tenantId);

    // Récupérer un budget appartenant à un tenant précis.
    @EntityGraph(attributePaths = {"account", "category"})
    Optional<Budget> findByIdAndTenant_Id(UUID budgetId, UUID tenantId);

    // Vérifier qu'un budget existe déjà pour :
    // un tenant + un compte + une catégorie + un mois.
    boolean existsByTenant_IdAndAccount_IdAndCategory_IdAndMonth(
            UUID tenantId,
            UUID accountId,
            UUID categoryId,
            LocalDate month
    );
}
