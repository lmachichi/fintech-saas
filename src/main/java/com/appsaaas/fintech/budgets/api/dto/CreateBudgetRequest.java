
package com.appsaaas.fintech.budgets.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateBudgetRequest(

        @NotNull(message = "Account ID is required")
        UUID accountId,

        @NotNull(message = "Category ID is required")
        UUID categoryId,

        @NotNull(message = "Month is required")
        LocalDate month,

        @NotNull(message = "Budget limit is required")
        @DecimalMin(
                value = "0.00",
                inclusive = false,
                message = "Budget limit must be greater than zero"
        )
        @Digits(
                integer = 17,
                fraction = 2,
                message = "Budget limit must have at most 2 decimal places"
        )
        BigDecimal limitAmount
) {
}
