
package com.appsaaas.fintech.transactions.api;

// DTO.
import com.appsaaas.fintech.transactions.api.dto.CreateTransactionRequest;
import com.appsaaas.fintech.transactions.api.dto.UpdateTransactionRequest;
import com.appsaaas.fintech.transactions.api.dto.TransactionResponse;

// Domain.
import com.appsaaas.fintech.transactions.domain.FinancialTransaction;

// Service.
import com.appsaaas.fintech.transactions.application.TransactionService;

// Spring Security.
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.access.prepost.PreAuthorize;

// Spring Web.
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

// Validation.
import jakarta.validation.Valid;

// Java.
import java.util.UUID;
import java.util.List;

// Controller REST.
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    // Injection du Service.
    public TransactionController(
            TransactionService transactionService) {

        this.transactionService = transactionService;
    }

    // ========================================
    // CRÉER UNE TRANSACTION
    // ========================================

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN', 'USER')")
    public TransactionResponse createTransaction(
            @Valid @RequestBody CreateTransactionRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        // Récupérer le tenant depuis le JWT.
        UUID tenantId = extractTenantId(jwt);

        // Appeler le Service.
        FinancialTransaction transaction =
                transactionService.createTransaction(
                        tenantId,
                        request.accountId(),
                        request.categoryId(),
                        request.type(),
                        request.amount(),
                        request.description(),
                        request.transactionDate()
                );

        // Transformer l'entité en DTO Response.
        return toResponse(transaction);
    }

    // ========================================
    // MODIFIER UNE TRANSACTION
    // ========================================

    @PutMapping("/{transactionId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN', 'USER')")
    public TransactionResponse updateTransaction(
            @PathVariable UUID transactionId,
            @Valid @RequestBody UpdateTransactionRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        // Récupérer le tenant depuis le JWT.
        UUID tenantId = extractTenantId(jwt);

        // Appeler le Service.
        FinancialTransaction transaction =
                transactionService.updateTransaction(
                        tenantId,
                        transactionId,
                        request.accountId(),
                        request.categoryId(),
                        request.type(),
                        request.amount(),
                        request.description(),
                        request.transactionDate()
                );

        // Transformer l'entité en DTO Response.
        return toResponse(transaction);
    }

    // ========================================
    // SUPPRIMER UNE TRANSACTION
    // ========================================

    @DeleteMapping("/{transactionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN', 'USER')")
    public void deleteTransaction(
            @PathVariable UUID transactionId,
            @AuthenticationPrincipal Jwt jwt) {

        // Récupérer le tenant depuis le JWT.
        UUID tenantId = extractTenantId(jwt);

        // Appeler le Service pour supprimer la transaction.
        transactionService.deleteTransaction(
                tenantId,
                transactionId
        );
    }

    // ========================================
    // EXTRAIRE LE TENANT DEPUIS LE JWT
    // ========================================

    private UUID extractTenantId(Jwt jwt) {

        String tenantId = jwt.getClaimAsString("tenantId");

        if (tenantId == null || tenantId.isBlank()) {
            throw new AccessDeniedException("Tenant access required");
        }

        return UUID.fromString(tenantId);
    }

    // ========================================
    // TRANSFORMER L'ENTITÉ EN DTO
    // ========================================

    private TransactionResponse toResponse(
            FinancialTransaction transaction) {

        return new TransactionResponse(
                transaction.getId(),
                transaction.getAccount().getId(),
                transaction.getCategory().getId(),
                transaction.getCategory().getName(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getDescription(),
                transaction.getTransactionDate(),
                transaction.getCreatedAt()
        );
    }

    // ========================================
    // RÉCUPÉRER LES TRANSACTIONS
    // ========================================

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN', 'USER')")
    public List<TransactionResponse> getTransactions(
            @AuthenticationPrincipal Jwt jwt) {

        // Récupérer le tenant depuis le JWT.
        UUID tenantId = extractTenantId(jwt);

        // Récupérer les transactions.
        return transactionService.getTransactions(tenantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }
}
