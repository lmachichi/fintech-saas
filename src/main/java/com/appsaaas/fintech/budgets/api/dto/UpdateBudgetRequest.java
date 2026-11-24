package com.appsaaas.fintech.budgets.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record UpdateBudgetRequest(

        @NotNull(message = "Budget limit is required")
        @DecimalMin(value = "0.00", inclusive = false,
                message = "Budget limit must be greater than zero")
        @Digits(integer = 17, fraction = 2,
                message = "Budget limit must have at most 2 decimal places")
        BigDecimal limitAmount
) {
}
