package com.appsaaas.fintech.reports.application;

import com.appsaaas.fintech.categories.domain.Category;
import com.appsaaas.fintech.categories.domain.CategoryType;
import com.appsaaas.fintech.categories.infrastructure.CategoryRepository;
import com.appsaaas.fintech.reports.api.dto.CashFlowReportResponse;
import com.appsaaas.fintech.reports.api.dto.ReportCategoryAmount;
import com.appsaaas.fintech.transactions.domain.TransactionType;
import com.appsaaas.fintech.transactions.infrastructure.CategoryTransactionTotal;
import com.appsaaas.fintech.transactions.infrastructure.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    public ReportService(
            TransactionRepository transactionRepository,
            CategoryRepository categoryRepository
    ) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
    }

    public CashFlowReportResponse getCashFlowReport(
            UUID tenantId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date must be on or after start date");
        }

        // La borne de fin est exclusive dans les requêtes, donc on ajoute un jour.
        LocalDate exclusiveEndDate = endDate.plusDays(1);
        BigDecimal totalIncome = transactionRepository
                .sumByTenantAndTypeAndTransactionDateRange(
                        tenantId, TransactionType.INCOME, startDate, exclusiveEndDate);
        BigDecimal totalExpenses = transactionRepository
                .sumByTenantAndTypeAndTransactionDateRange(
                        tenantId, TransactionType.EXPENSE, startDate, exclusiveEndDate);

        List<CategoryTransactionTotal> totals = transactionRepository
                .sumByTenantAndTransactionDateRangeGroupByCategoryAndType(
                        tenantId, startDate, exclusiveEndDate);
        Map<UUID, BigDecimal> incomeTotals = new HashMap<>();
        Map<UUID, BigDecimal> expenseTotals = new HashMap<>();
        for (CategoryTransactionTotal total : totals) {
            Map<UUID, BigDecimal> destination = total.getType() == TransactionType.INCOME
                    ? incomeTotals
                    : expenseTotals;
            destination.put(total.getCategoryId(), total.getTotalAmount());
        }

        List<Category> categories = new ArrayList<>(
                categoryRepository.findAllByTenantIsNull());
        categories.addAll(categoryRepository.findAllByTenant_Id(tenantId));
        categories.sort(Comparator.comparing(
                Category::getName, String.CASE_INSENSITIVE_ORDER));

        List<ReportCategoryAmount> incomeByCategory = categories.stream()
                .filter(category -> category.getType() == CategoryType.INCOME)
                .map(category -> new ReportCategoryAmount(
                        category.getId(),
                        category.getName(),
                        incomeTotals.getOrDefault(category.getId(), BigDecimal.ZERO)))
                .toList();
        List<ReportCategoryAmount> expensesByCategory = categories.stream()
                .filter(category -> category.getType() == CategoryType.EXPENSE)
                .map(category -> new ReportCategoryAmount(
                        category.getId(),
                        category.getName(),
                        expenseTotals.getOrDefault(category.getId(), BigDecimal.ZERO)))
                .toList();

        return new CashFlowReportResponse(
                startDate,
                endDate,
                totalIncome,
                totalExpenses,
                totalIncome.subtract(totalExpenses),
                incomeByCategory,
                expensesByCategory
        );
    }
}
