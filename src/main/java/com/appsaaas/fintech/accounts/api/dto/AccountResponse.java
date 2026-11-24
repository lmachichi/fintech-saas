
package com.appsaaas.fintech.accounts.api.dto;

import com.appsaaas.fintech.accounts.domain.AccountType;
import com.appsaaas.fintech.accounts.domain.AccountStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record AccountResponse(

        UUID id,
        String name,
        AccountType type,
        String currency,
        BigDecimal initialBalance,
        BigDecimal currentBalance,
        AccountStatus status,
        LocalDateTime createdAt

) {
}
