
package com.appsaaas.fintech.accounts.api;

// DTO pour créer un compte.
import com.appsaaas.fintech.accounts.api.dto.CreateAccountRequest;

// DTO pour retourner les informations du compte.
import com.appsaaas.fintech.accounts.api.dto.AccountResponse;

// Service métier.
import com.appsaaas.fintech.accounts.application.AccountService;

// Entité Account.
import com.appsaaas.fintech.accounts.domain.Account;

// UUID.
import java.util.UUID;

// Liste.
import java.util.List;

// Spring MVC.
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

// Validation.
import jakarta.validation.Valid;

// Spring Security.
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    // Injection du Service.
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // ======================================================
    // 1. CRÉER UN COMPTE
    // ======================================================

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<AccountResponse> createAccount(

            @Valid @RequestBody CreateAccountRequest request,

            @AuthenticationPrincipal Jwt jwt

    ) {

        // Récupérer le Tenant depuis le JWT.
        UUID tenantId = extractTenantId(jwt);

        // Appeler le Service pour créer le compte.
        Account account = accountService.createAccount(
                tenantId,
                request.name(),
                request.type(),
                request.currency(),
                request.initialBalance()
        );

        // Transformer l'entité en DTO.
        AccountResponse response = toResponse(account);

        // Retourner HTTP 201 CREATED.
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ======================================================
    // 2. LISTER LES COMPTES DU TENANT CONNECTÉ
    // ======================================================

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<List<AccountResponse>> getAccounts(

            @AuthenticationPrincipal Jwt jwt

    ) {

        // Récupérer le Tenant depuis le JWT.
        UUID tenantId = extractTenantId(jwt);

        // Récupérer uniquement les comptes de ce Tenant.
        List<Account> accounts =
                accountService.getAccounts(tenantId);

        // Transformer les entités en DTO.
        List<AccountResponse> response = accounts.stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    // ======================================================
    // 3. EXTRAIRE LE TENANT ID DU JWT
    // ======================================================

    private UUID extractTenantId(Jwt jwt) {

        String tenantIdClaim = jwt.getClaimAsString("tenantId");

        // Refuser l'accès si le JWT ne possède pas de Tenant.
        if (tenantIdClaim == null || tenantIdClaim.isBlank()) {
            throw new AccessDeniedException(
                    "Accès refusé : aucun Tenant associé à cet utilisateur"
            );
        }

        return UUID.fromString(tenantIdClaim);
    }

    // ======================================================
    // 4. TRANSFORMER ACCOUNT EN ACCOUNTRESPONSE
    // ======================================================

    private AccountResponse toResponse(Account account) {

        return new AccountResponse(
                account.getId(),
                account.getName(),
                account.getType(),
                account.getCurrency(),
                account.getInitialBalance(),
                account.getCurrentBalance(),
                account.getStatus(),
                account.getCreatedAt()
        );
    }
}
