
package com.appsaaas.fintech.reports.infrastructure;

import com.appsaaas.fintech.transactions.domain.FinancialTransaction;

import com.appsaaas.fintech.transactions.domain.TransactionType;

import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ReportRepository
        extends Repository<FinancialTransaction, UUID> {

    // ========================================
    // 1. TOTAUX PAR DEVISE
    // ========================================

    @Query("SELECT t.account.currency AS currency, "
            + "t.type AS type, "
            + "SUM(t.amount) AS totalAmount "
            + "FROM FinancialTransaction t "
            + "WHERE t.tenant.id = :tenantId "
            + "AND (:accountId IS NULL OR t.account.id = :accountId) "
            + "AND t.transactionDate >= :startDate "
            + "AND t.transactionDate < :endDate "
            + "GROUP BY t.account.currency, t.type "
            + "ORDER BY t.account.currency, t.type")
    List<ReportCurrencyTotal> getReportTotalsByCurrency(
            @Param("tenantId") UUID tenantId,
            @Param("accountId") UUID accountId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // ========================================
    // 2. TOTAUX PAR CATÉGORIE
    // ========================================

    @Query("SELECT c.id AS categoryId, "
            + "c.name AS categoryName, "
            + "t.type AS type, "
            + "t.account.currency AS currency, "
            + "SUM(t.amount) AS totalAmount "
            + "FROM FinancialTransaction t "
            + "JOIN t.category c "
            + "WHERE t.tenant.id = :tenantId "
            + "AND (:accountId IS NULL OR t.account.id = :accountId) "
            + "AND t.transactionDate >= :startDate "
            + "AND t.transactionDate < :endDate "
            + "GROUP BY c.id, c.name, t.type, t.account.currency "
            + "ORDER BY t.type, t.account.currency, c.name")
    List<ReportCategoryTotal> getReportTotalsByCategory(
            @Param("tenantId") UUID tenantId,
            @Param("accountId") UUID accountId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // ========================================
    // 3. TOTAUX MENSUELS
    // ========================================

    @Query("SELECT "
            + "FUNCTION('YEAR', t.transactionDate) AS year, "
            + "FUNCTION('MONTH', t.transactionDate) AS month, "
            + "t.account.currency AS currency, "
            + "t.type AS type, "
            + "SUM(t.amount) AS totalAmount "
            + "FROM FinancialTransaction t "
            + "WHERE t.tenant.id = :tenantId "
            + "AND (:accountId IS NULL OR t.account.id = :accountId) "
            + "AND t.transactionDate >= :startDate "
            + "AND t.transactionDate < :endDate "
            + "GROUP BY "
            + "FUNCTION('YEAR', t.transactionDate), "
            + "FUNCTION('MONTH', t.transactionDate), "
            + "t.account.currency, "
            + "t.type "
            + "ORDER BY year, month, currency, type")
    List<ReportMonthlyTotal> getReportMonthlyTotals(
            @Param("tenantId") UUID tenantId,
            @Param("accountId") UUID accountId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
