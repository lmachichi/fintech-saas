
package com.appsaaas.fintech.budgets.application;

import com.appsaaas.fintech.accounts.domain.Account;
import com.appsaaas.fintech.accounts.infrastructure.AccountRepository;
import com.appsaaas.fintech.budgets.domain.Budget;
import com.appsaaas.fintech.budgets.infrastructure.BudgetRepository;
import com.appsaaas.fintech.categories.domain.Category;
import com.appsaaas.fintech.categories.domain.CategoryType;
import com.appsaaas.fintech.categories.infrastructure.CategoryRepository;
import com.appsaaas.fintech.tenants.domain.Tenant;
import com.appsaaas.fintech.tenants.infrastructure.TenantRepository;
import com.appsaaas.fintech.transactions.domain.TransactionType;
import com.appsaaas.fintech.transactions.infrastructure.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final TenantRepository tenantRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    public BudgetService(
            BudgetRepository budgetRepository,
            TenantRepository tenantRepository,
            AccountRepository accountRepository,
            CategoryRepository categoryRepository,
            TransactionRepository transactionRepository
    ) {
        this.budgetRepository = budgetRepository;
        this.tenantRepository = tenantRepository;
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
    }

    // ==========================================================
    // 1. CRÉER UN BUDGET
    // ==========================================================

    public BudgetOverview createBudget(
            UUID tenantId,
            UUID accountId,
            UUID categoryId,
            LocalDate month,
            BigDecimal limitAmount
    ) {

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Tenant not found"));

        Account account = accountRepository
                .findByIdAndTenant_Id(accountId, tenantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Account not found"));

        Category category = categoryRepository
                .findByIdAndTenant_Id(categoryId, tenantId)
                .or(() -> categoryRepository.findByIdAndTenantIsNull(categoryId))
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));

        if (!account.getStatus().name().equals("ACTIVE")) {
            throw new IllegalArgumentException("Account is inactive");
        }

        if (!category.isActive()) {
            throw new IllegalArgumentException("Category is inactive");
        }

        if (category.getType() != CategoryType.EXPENSE) {
            throw new IllegalArgumentException(
                    "A budget can only use an expense category");
        }

        if (month == null || month.getDayOfMonth() != 1) {
            throw new IllegalArgumentException(
                    "Month must be represented by its first day");
        }

        if (limitAmount == null
                || limitAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Budget limit must be greater than zero");
        }

        boolean alreadyExists =
                budgetRepository.existsByTenant_IdAndAccount_IdAndCategory_IdAndMonth(
                        tenantId,
                        accountId,
                        categoryId,
                        month
                );

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "A budget already exists for this account, category and month");
        }

        Budget budget = new Budget(
                tenant,
                account,
                category,
                month,
                limitAmount
        );

        return toOverview(tenantId, budgetRepository.save(budget));
    }

    // ==========================================================
    // 2. MODIFIER LE PLAFOND
    // ==========================================================

    public BudgetOverview updateLimit(
            UUID tenantId,
            UUID budgetId,
            BigDecimal limitAmount
    ) {

        Budget budget = budgetRepository
                .findByIdAndTenant_Id(budgetId, tenantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Budget not found"));

        budget.updateLimitAmount(limitAmount);

        return toOverview(tenantId, budgetRepository.save(budget));
    }

    // ==========================================================
    // 3. DÉSACTIVER UN BUDGET
    // ==========================================================

    public BudgetOverview deactivateBudget(
            UUID tenantId,
            UUID budgetId
    ) {

        Budget budget = budgetRepository
                .findByIdAndTenant_Id(budgetId, tenantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Budget not found"));

        budget.deactivate();

        return toOverview(tenantId, budgetRepository.save(budget));
    }

    // ==========================================================
    // 4. ACTIVER UN BUDGET
    // ==========================================================

    public BudgetOverview activateBudget(
            UUID tenantId,
            UUID budgetId
    ) {

        Budget budget = budgetRepository
                .findByIdAndTenant_Id(budgetId, tenantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Budget not found"));

        budget.activate();

        return toOverview(tenantId, budgetRepository.save(budget));
    }

    // ==========================================================
    // 5. RÉCUPÉRER TOUS LES BUDGETS
    // ==========================================================

    @Transactional(readOnly = true)
    public List<BudgetOverview> getBudgets(UUID tenantId) {

        return budgetRepository
                .findAllByTenant_IdOrderByMonthDesc(tenantId)
                .stream()
                .map(budget -> toOverview(tenantId, budget))
                .toList();
    }

    // ==========================================================
    // 6. CALCULER LES INFORMATIONS DU BUDGET
    // ==========================================================

    private BudgetOverview toOverview(
            UUID tenantId,
            Budget budget
    ) {

        LocalDate startDate = budget.getMonth();
        LocalDate endDate = startDate.plusMonths(1);

        BigDecimal spentAmount = transactionRepository
                .sumByTenantAccountCategoryTypeAndTransactionDateRange(
                        tenantId,
                        budget.getAccount().getId(),
                        budget.getCategory().getId(),
                        TransactionType.EXPENSE,
                        startDate,
                        endDate
                );

        BigDecimal remainingAmount =
                budget.getLimitAmount().subtract(spentAmount);

        BigDecimal percentageUsed = spentAmount
                .divide(budget.getLimitAmount(), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);

        return new BudgetOverview(
                budget,
                spentAmount,
                remainingAmount,
                percentageUsed
        );
    }

    public void deleteBudget(UUID tenantId, UUID budgetId) {

        Budget budget = budgetRepository
                .findByIdAndTenant_Id(budgetId, tenantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Budget not found"));

        budgetRepository.delete(budget);
    }
}
