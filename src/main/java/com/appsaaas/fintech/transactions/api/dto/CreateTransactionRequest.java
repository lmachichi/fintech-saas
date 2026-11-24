package com.appsaaas.fintech.transactions.api.dto;

import com.appsaaas.fintech.transactions.domain.TransactionType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateTransactionRequest(

        @NotNull(message = "Account ID is required")
        UUID accountId,

        @NotNull(message = "Category ID is required")
        UUID categoryId,

        @NotNull(message = "Transaction type is required")
        TransactionType type,

        @NotNull(message = "Amount is required")
        @DecimalMin(
                value = "0.00",
                inclusive = false,
                message = "Amount must be greater than zero"
        )
        @Digits(
                integer = 17,
                fraction = 2,
                message = "Amount must have at most 2 decimal places"
        )
        BigDecimal amount,

        @Size(
                max = 255,
                message = "Description must not exceed 255 characters"
        )
        String description,

        @NotNull(message = "Transaction date is required")
        LocalDate transactionDate

) {
}