package com.appsaaas.fintech.reports.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CashFlowReportResponse(
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal netAmount,
        List<ReportCategoryAmount> incomeByCategory,
        List<ReportCategoryAmount> expensesByCategory
) {
}
