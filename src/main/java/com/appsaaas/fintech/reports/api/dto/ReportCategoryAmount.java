package com.appsaaas.fintech.reports.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ReportCategoryAmount(
        UUID categoryId,
        String categoryName,
        BigDecimal totalAmount
) {
}
