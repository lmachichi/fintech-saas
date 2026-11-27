
package com.appsaaas.fintech.reports.api.dto;

import com.appsaaas.fintech.transactions.domain.TransactionType;

import java.math.BigDecimal;
import java.util.UUID;

public record ReportCategoryTotalResponse(

        UUID categoryId,

        String categoryName,

        TransactionType type,

        String currency,

        BigDecimal totalAmount

) {}
