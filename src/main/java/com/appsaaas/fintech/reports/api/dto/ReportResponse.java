
package com.appsaaas.fintech.reports.api.dto;

import java.util.List;

public record ReportResponse(

        List<ReportCurrencyTotalResponse> totals,

        List<ReportCategoryTotalResponse> categories,

        List<ReportMonthlyTotalResponse> monthly

) {}
