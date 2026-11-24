package com.appsaaas.fintech.dashboard.application;

import com.appsaaas.fintech.transactions.domain.TransactionType;
import com.appsaaas.fintech.transactions.infrastructure.TransactionRepository;
import com.appsaaas.fintech.transactions.infrastructure.CategoryTransactionTotal;
import com.appsaaas.fintech.categories.domain.Category;
import com.appsaaas.fintech.categories.domain.CategoryType;
import com.appsaaas.fintech.categories.infrastructure.CategoryRepository;
import com.appsaaas.fintech.dashboard.api.dto.CategoryAmountResponse;
import com.appsaaas.fintech.dashboard.api.dto.MonthlyCashFlowResponse;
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
public class DashboardService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    public DashboardService(
            TransactionRepository transactionRepository,
            CategoryRepository categoryRepository
    ) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
    }

    public MonthlyCashFlowResponse getMonthlyCashFlow(
            UUID tenantId,
            LocalDate month
    ) {
        if (month == null || month.getDayOfMonth() != 1) {
            throw new IllegalArgumentException(
                    "Month must be represented by its first day");
        }

        LocalDate endDate = month.plusMonths(1);
        BigDecimal totalIncome = transactionRepository
                .sumByTenantAndTypeAndTransactionDateRange(
                        tenantId, TransactionType.INCOME, month, endDate);
        BigDecimal totalExpenses = transactionRepository
                .sumByTenantAndTypeAndTransactionDateRange(
                        tenantId, TransactionType.EXPENSE, month, endDate);

        List<CategoryTransactionTotal> groupedTotals = transactionRepository
                .sumByTenantAndTransactionDateRangeGroupByCategoryAndType(
                        tenantId, month, endDate);
        Map<UUID, BigDecimal> incomeTotals = new HashMap<>();
        Map<UUID, BigDecimal> expenseTotals = new HashMap<>();
        for (CategoryTransactionTotal total : groupedTotals) {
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

        List<CategoryAmountResponse> incomeByCategory = categories.stream()
                .filter(category -> category.getType() == CategoryType.INCOME)
                .map(category -> new CategoryAmountResponse(
                        category.getId(),
                        category.getName(),
                        incomeTotals.getOrDefault(category.getId(), BigDecimal.ZERO)))
                .toList();
        List<CategoryAmountResponse> expensesByCategory = categories.stream()
                .filter(category -> category.getType() == CategoryType.EXPENSE)
                .map(category -> new CategoryAmountResponse(
                        category.getId(),
                        category.getName(),
                        expenseTotals.getOrDefault(category.getId(), BigDecimal.ZERO)))
                .toList();

        return new MonthlyCashFlowResponse(
                month,
                totalIncome,
                totalExpenses,
                totalIncome.subtract(totalExpenses),
                incomeByCategory,
                expensesByCategory
        );
    }
}
