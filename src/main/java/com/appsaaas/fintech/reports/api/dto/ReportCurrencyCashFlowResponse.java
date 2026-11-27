
package com.appsaaas.fintech.reports.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record ReportCurrencyCashFlowResponse(
        String currency,
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal netAmount,
        List<ReportCategoryAmount> incomeByCategory,
        List<ReportCategoryAmount> expensesByCategory
) {
}
