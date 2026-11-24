package com.appsaaas.fintech.transactions.api.dto;

import com.appsaaas.fintech.transactions.domain.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionResponse(

        UUID id,

        UUID accountId,

        UUID categoryId,

        String categoryName,

        TransactionType type,

        BigDecimal amount,

        String description,

        LocalDate transactionDate,

        LocalDateTime createdAt

) {
}