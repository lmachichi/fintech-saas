
package com.appsaaas.fintech.accounts.api;

// DTOs.
import com.appsaaas.fintech.accounts.api.dto.CreateAccountRequest;
import com.appsaaas.fintech.accounts.api.dto.UpdateAccountRequest;
import com.appsaaas.fintech.accounts.api.dto.AccountResponse;

// Service.
import com.appsaaas.fintech.accounts.application.AccountService;

// Entité.
import com.appsaaas.fintech.accounts.domain.Account;

// Java.
import java.util.UUID;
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

        UUID tenantId = extractTenantId(jwt);

        Account account = accountService.createAccount(
                tenantId,
                request.name(),
                request.type(),
                request.currency(),
                request.initialBalance()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(account));
    }

    // ======================================================
    // 2. LISTER LES COMPTES
    // ======================================================

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<List<AccountResponse>> getAccounts(
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID tenantId = extractTenantId(jwt);

        List<Account> accounts =
                accountService.getAccounts(tenantId);

        List<AccountResponse> response = accounts.stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    // ======================================================
    // 3. MODIFIER UN COMPTE
    // ======================================================

    @PutMapping("/{accountId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<AccountResponse> updateAccount(
            @PathVariable UUID accountId,
            @Valid @RequestBody UpdateAccountRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID tenantId = extractTenantId(jwt);

        Account account = accountService.updateAccount(
                tenantId,
                accountId,
                request.name()
        );

        return ResponseEntity.ok(toResponse(account));
    }

    // ======================================================
    // 4. DÉSACTIVER UN COMPTE
    // ======================================================

    @PatchMapping("/{accountId}/deactivate")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<AccountResponse> deactivateAccount(
            @PathVariable UUID accountId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID tenantId = extractTenantId(jwt);

        Account account = accountService.deactivateAccount(
                tenantId,
                accountId
        );

        return ResponseEntity.ok(toResponse(account));
    }

    // ======================================================
    // 5. RÉACTIVER UN COMPTE
    // ======================================================

    @PatchMapping("/{accountId}/activate")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<AccountResponse> activateAccount(
            @PathVariable UUID accountId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID tenantId = extractTenantId(jwt);

        Account account = accountService.activateAccount(
                tenantId,
                accountId
        );

        return ResponseEntity.ok(toResponse(account));
    }

    // ======================================================
    // 6. EXTRAIRE LE TENANT ID DU JWT
    // ======================================================

    private UUID extractTenantId(Jwt jwt) {

        String tenantIdClaim = jwt.getClaimAsString("tenantId");

        if (tenantIdClaim == null || tenantIdClaim.isBlank()) {
            throw new AccessDeniedException(
                    "Accès refusé : aucun Tenant associé à cet utilisateur"
            );
        }

        try {
            return UUID.fromString(tenantIdClaim);
        } catch (IllegalArgumentException exception) {
            throw new AccessDeniedException(
                    "Accès refusé : Tenant ID invalide"
            );
        }
    }

    // ======================================================
    // 7. TRANSFORMER ACCOUNT EN ACCOUNTRESPONSE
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
