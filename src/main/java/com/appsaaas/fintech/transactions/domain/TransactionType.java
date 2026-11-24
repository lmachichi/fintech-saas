package com.appsaaas.fintech.transactions.domain;

// Les deux types d'opérations financières.
public enum TransactionType {

    // Argent reçu sur le compte.
    INCOME,

    // Argent dépensé depuis le compte.
    EXPENSE
}