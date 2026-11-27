
package com.appsaaas.fintech.reports.infrastructure;

import com.appsaaas.fintech.transactions.domain.TransactionType;

import java.math.BigDecimal;

public interface ReportMonthlyTotal {

    Integer getYear();

    Integer getMonth();

    String getCurrency();

    TransactionType getType();

    BigDecimal getTotalAmount();
}
