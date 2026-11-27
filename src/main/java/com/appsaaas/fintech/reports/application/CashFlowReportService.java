
package com.appsaaas.fintech.reports.application;

import com.appsaaas.fintech.accounts.infrastructure.AccountRepository;
import com.appsaaas.fintech.categories.domain.Category;
import com.appsaaas.fintech.categories.domain.CategoryType;
import com.appsaaas.fintech.categories.infrastructure.CategoryRepository;
import com.appsaaas.fintech.reports.api.dto.CashFlowReportResponse;
import com.appsaaas.fintech.reports.api.dto.ReportCategoryAmount;
import com.appsaaas.fintech.reports.api.dto.ReportCurrencyCashFlowResponse;
import com.appsaaas.fintech.reports.infrastructure.ReportCategoryTotal;
import com.appsaaas.fintech.reports.infrastructure.ReportCurrencyTotal;
import com.appsaaas.fintech.reports.infrastructure.ReportRepository;
import com.appsaaas.fintech.transactions.domain.TransactionType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CashFlowReportService {

    private final ReportRepository reportRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;

    public CashFlowReportService(
            ReportRepository reportRepository,
            AccountRepository accountRepository,
            CategoryRepository categoryRepository
    ) {
        this.reportRepository = reportRepository;
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
    }

    public CashFlowReportResponse getCashFlowReport(
            UUID tenantId,
            LocalDate startDate,
            LocalDate endDate
    ) {

        // 1. Validation des dates
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date must be on or after start date"
            );
        }

        // 2. La date de fin est exclusive dans les requêtes SQL.
        LocalDate exclusiveEndDate = endDate.plusDays(1);

        // 3. Récupérer les devises des comptes du tenant.
        List<String> currencies = accountRepository
                .findAllByTenant_Id(tenantId)
                .stream()
                .map(account -> account.getCurrency())
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();

        // 4. Récupérer les totaux regroupés par devise et type.
        List<ReportCurrencyTotal> currencyTotals =
                reportRepository.getReportTotalsByCurrency(
                        tenantId,
                        null,
                        startDate,
                        exclusiveEndDate
                );

        // 5. Récupérer les totaux regroupés par catégorie,
        // devise et type.
        List<ReportCategoryTotal> categoryTotals =
                reportRepository.getReportTotalsByCategory(
                        tenantId,
                        null,
                        startDate,
                        exclusiveEndDate
                );

        // 6. Récupérer les catégories globales et celles du tenant.
        List<Category> categories = new ArrayList<>(
                categoryRepository.findAllByTenantIsNull()
        );

        categories.addAll(
                categoryRepository.findAllByTenant_Id(tenantId)
        );

        categories.sort(
                Comparator.comparing(
                        Category::getName,
                        String.CASE_INSENSITIVE_ORDER
                )
        );

        // 7. Construire un rapport indépendant pour chaque devise.
        List<ReportCurrencyCashFlowResponse> currencyReports =
                currencies.stream()
                        .map(currency -> buildCurrencyReport(
                                currency,
                                currencyTotals,
                                categoryTotals,
                                categories
                        ))
                        .toList();

        // 8. Retourner le rapport complet.
        return new CashFlowReportResponse(
                startDate,
                endDate,
                currencyReports
        );
    }

    private ReportCurrencyCashFlowResponse buildCurrencyReport(
            String currency,
            List<ReportCurrencyTotal> currencyTotals,
            List<ReportCategoryTotal> categoryTotals,
            List<Category> categories
    ) {

        // Totaux de cette devise uniquement.
        BigDecimal totalIncome = currencyTotals.stream()
                .filter(total -> currency.equals(total.getCurrency()))
                .filter(total -> total.getType() == TransactionType.INCOME)
                .map(ReportCurrencyTotal::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpenses = currencyTotals.stream()
                .filter(total -> currency.equals(total.getCurrency()))
                .filter(total -> total.getType() == TransactionType.EXPENSE)
                .map(ReportCurrencyTotal::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Totaux par catégorie pour cette devise.
        Map<UUID, BigDecimal> incomeTotals = new HashMap<>();
        Map<UUID, BigDecimal> expenseTotals = new HashMap<>();

        for (ReportCategoryTotal total : categoryTotals) {

            if (!currency.equals(total.getCurrency())) {
                continue;
            }

            Map<UUID, BigDecimal> destination =
                    total.getType() == TransactionType.INCOME
                            ? incomeTotals
                            : expenseTotals;

            destination.put(
                    total.getCategoryId(),
                    total.getTotalAmount()
            );
        }

        // Catégories de revenus.
        List<ReportCategoryAmount> incomeByCategory = categories.stream()
                .filter(category -> category.getType() == CategoryType.INCOME)
                .map(category -> new ReportCategoryAmount(
                        category.getId(),
                        category.getName(),
                        incomeTotals.getOrDefault(
                                category.getId(),
                                BigDecimal.ZERO
                        )
                ))
                .toList();

        // Catégories de dépenses.
        List<ReportCategoryAmount> expensesByCategory = categories.stream()
                .filter(category -> category.getType() == CategoryType.EXPENSE)
                .map(category -> new ReportCategoryAmount(
                        category.getId(),
                        category.getName(),
                        expenseTotals.getOrDefault(
                                category.getId(),
                                BigDecimal.ZERO
                        )
                ))
                .toList();

        // Résultat de cette devise.
        return new ReportCurrencyCashFlowResponse(
                currency,
                totalIncome,
                totalExpenses,
                totalIncome.subtract(totalExpenses),
                incomeByCategory,
                expensesByCategory
        );
    }
}
