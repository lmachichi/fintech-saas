
package com.appsaaas.fintech.reports.api.dto;

import java.time.LocalDate;
import java.util.List;

public record CashFlowReportResponse(
        LocalDate startDate,
        LocalDate endDate,
        List<ReportCurrencyCashFlowResponse> currencies
) {
}
