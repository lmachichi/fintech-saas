
package com.appsaaas.fintech.accounts.api.dto;

// Validation des données reçues.
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// DTO utilisé pour modifier un compte.
public record UpdateAccountRequest(

        // Le nom est obligatoire.
        @NotBlank(message = "Account name is required")

        // Le nom ne doit pas dépasser 100 caractères.
        @Size(
                max = 100,
                message = "Account name must not exceed 100 characters"
        )
        String name

) {
}
