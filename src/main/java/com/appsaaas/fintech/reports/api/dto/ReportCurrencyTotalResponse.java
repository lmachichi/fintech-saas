
package com.appsaaas.fintech.reports.api.dto;

import com.appsaaas.fintech.transactions.domain.TransactionType;

import java.math.BigDecimal;

public record ReportCurrencyTotalResponse(

        String currency,

        TransactionType type,

        BigDecimal totalAmount

) {}
