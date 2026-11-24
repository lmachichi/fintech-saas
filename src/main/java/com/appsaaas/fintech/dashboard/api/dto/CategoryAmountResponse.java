package com.appsaaas.fintech.dashboard.api.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CategoryAmountResponse(
        UUID categoryId,
        String categoryName,
        BigDecimal totalAmount
) {
}
