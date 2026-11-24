package com.appsaaas.fintech.transactions.infrastructure;

import com.appsaaas.fintech.transactions.domain.TransactionType;

import java.math.BigDecimal;
import java.util.UUID;

/** Projection des totaux de transactions groupés par catégorie et type. */
public interface CategoryTransactionTotal {

    UUID getCategoryId();

    String getCategoryName();

    TransactionType getType();

    BigDecimal getTotalAmount();
}
