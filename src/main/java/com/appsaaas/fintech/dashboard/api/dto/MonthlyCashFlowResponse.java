package com.appsaaas.fintech.dashboard.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record MonthlyCashFlowResponse(
        LocalDate month,
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal netAmount,
        List<CategoryAmountResponse> incomeByCategory,
        List<CategoryAmountResponse> expensesByCategory
) {
}
