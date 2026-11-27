
package com.appsaaas.fintech.reports.infrastructure;

import com.appsaaas.fintech.transactions.domain.TransactionType;

import java.math.BigDecimal;

public interface ReportCurrencyTotal {

    String getCurrency();

    TransactionType getType();

    BigDecimal getTotalAmount();
}
