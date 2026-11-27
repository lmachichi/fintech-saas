
package com.appsaaas.fintech.reports.api.dto;

import com.appsaaas.fintech.transactions.domain.TransactionType;

import java.math.BigDecimal;

public record ReportMonthlyTotalResponse(

        Integer year,

        Integer month,

        String currency,

        TransactionType type,

        BigDecimal totalAmount

) {}
