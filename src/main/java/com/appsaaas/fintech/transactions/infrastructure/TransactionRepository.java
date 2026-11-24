package com.appsaaas.fintech.transactions.infrastructure;

// Importations
import com.appsaaas.fintech.transactions.domain.FinancialTransaction;
import com.appsaaas.fintech.transactions.domain.TransactionType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;
import java.time.LocalDate;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;

// Repository pour accéder aux transactions.
public interface TransactionRepository
        extends JpaRepository<FinancialTransaction, UUID> {

    // Récupérer toutes les transactions d'un tenant.


    // Récupérer les transactions du tenant
    // en chargeant également le compte et la catégorie.
    @EntityGraph(attributePaths = {"account", "category"})
    List<FinancialTransaction> findAllByTenant_Id(UUID tenantId);

    // Additionne les dépenses d'un tenant et d'une catégorie sur une période.
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM FinancialTransaction t "
            + "WHERE t.tenant.id = :tenantId "
            + "AND t.category.id = :categoryId "
            + "AND t.type = :type "
            + "AND t.transactionDate >= :startDate "
            + "AND t.transactionDate < :endDate")
    BigDecimal sumByTenantCategoryTypeAndTransactionDateRange(
            @Param("tenantId") UUID tenantId,
            @Param("categoryId") UUID categoryId,
            @Param("type") TransactionType type,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // Additionne les transactions d'un type donné sur une période pour un tenant.
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM FinancialTransaction t "
            + "WHERE t.tenant.id = :tenantId "
            + "AND t.type = :type "
            + "AND t.transactionDate >= :startDate "
            + "AND t.transactionDate < :endDate")
    BigDecimal sumByTenantAndTypeAndTransactionDateRange(
            @Param("tenantId") UUID tenantId,
            @Param("type") TransactionType type,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // Regroupe les montants du tenant par catégorie et type sur une période.
    @Query("SELECT c.id AS categoryId, c.name AS categoryName, "
            + "t.type AS type, SUM(t.amount) AS totalAmount "
            + "FROM FinancialTransaction t JOIN t.category c "
            + "WHERE t.tenant.id = :tenantId "
            + "AND t.transactionDate >= :startDate "
            + "AND t.transactionDate < :endDate "
            + "GROUP BY c.id, c.name, t.type "
            + "ORDER BY t.type, c.name")
    List<CategoryTransactionTotal> sumByTenantAndTransactionDateRangeGroupByCategoryAndType(
            @Param("tenantId") UUID tenantId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
