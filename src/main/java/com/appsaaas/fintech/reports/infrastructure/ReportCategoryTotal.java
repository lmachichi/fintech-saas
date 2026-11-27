
package com.appsaaas.fintech.reports.infrastructure;

import com.appsaaas.fintech.transactions.domain.TransactionType;

import java.math.BigDecimal;
import java.util.UUID;

public interface ReportCategoryTotal {

    UUID getCategoryId();

    String getCategoryName();

    TransactionType getType();

    String getCurrency();

    BigDecimal getTotalAmount();
}
