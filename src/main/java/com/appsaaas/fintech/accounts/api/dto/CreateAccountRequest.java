
package com.appsaaas.fintech.accounts.api.dto;

import com.appsaaas.fintech.accounts.domain.AccountType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record CreateAccountRequest(

        @NotBlank
        String name,

        @NotNull
        AccountType type,

        @NotBlank
        @Pattern(regexp = "^[A-Z]{3}$")
        String currency,

        @NotNull
        @DecimalMin("0.00")
        BigDecimal initialBalance

) {
}
