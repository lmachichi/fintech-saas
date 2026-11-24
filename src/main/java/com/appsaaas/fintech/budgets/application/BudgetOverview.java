package com.appsaaas.fintech.budgets.application;

import com.appsaaas.fintech.budgets.domain.Budget;

import java.math.BigDecimal;

/** Budget avec les dépenses et le solde calculés depuis les transactions. */
public record BudgetOverview(
        Budget budget,
        BigDecimal spentAmount,
        BigDecimal remainingAmount,
        BigDecimal percentageUsed
) {
}
