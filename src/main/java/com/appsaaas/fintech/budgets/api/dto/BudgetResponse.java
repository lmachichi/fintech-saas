
package com.appsaaas.fintech.budgets.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record BudgetResponse(
        UUID id,
        UUID accountId,
        String accountName,
        String currency,
        UUID categoryId,
        String categoryName,
        LocalDate month,
        BigDecimal limitAmount,
        BigDecimal spentAmount,
        BigDecimal remainingAmount,
        BigDecimal percentageUsed,
        boolean active,
        LocalDateTime createdAt
) {
}
