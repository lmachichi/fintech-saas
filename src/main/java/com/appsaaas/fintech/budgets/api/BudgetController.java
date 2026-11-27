
package com.appsaaas.fintech.budgets.api;

import com.appsaaas.fintech.budgets.api.dto.BudgetResponse;
import com.appsaaas.fintech.budgets.api.dto.CreateBudgetRequest;
import com.appsaaas.fintech.budgets.api.dto.UpdateBudgetRequest;
import com.appsaaas.fintech.budgets.application.BudgetService;
import com.appsaaas.fintech.budgets.application.BudgetOverview;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    // ==========================================================
    // 1. CRÉER UN BUDGET
    // ==========================================================

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public BudgetResponse createBudget(
            @Valid @RequestBody CreateBudgetRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {









        UUID tenantId = extractTenantId(jwt);

        BudgetOverview overview = budgetService.createBudget(
                tenantId,
                request.accountId(),
                request.categoryId(),
                request.month(),
                request.limitAmount()
        );

        return toResponse(overview);
    }

    // ==========================================================
    // 2. RÉCUPÉRER TOUS LES BUDGETS
    // ==========================================================

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN', 'USER')")
    public List<BudgetResponse> getBudgets(
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID tenantId = extractTenantId(jwt);

        return budgetService.getBudgets(tenantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ==========================================================
    // 3. MODIFIER LE PLAFOND D'UN BUDGET
    // ==========================================================

    @PutMapping("/{budgetId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public BudgetResponse updateLimit(
            @PathVariable UUID budgetId,
            @Valid @RequestBody UpdateBudgetRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID tenantId = extractTenantId(jwt);

        BudgetOverview overview = budgetService.updateLimit(
                tenantId,
                budgetId,
                request.limitAmount()
        );

        return toResponse(overview);
    }

    // ==========================================================
    // 4. DÉSACTIVER UN BUDGET
    // ==========================================================

    @PatchMapping("/{budgetId}/deactivate")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public BudgetResponse deactivateBudget(
            @PathVariable UUID budgetId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID tenantId = extractTenantId(jwt);

        return toResponse(
                budgetService.deactivateBudget(tenantId, budgetId)
        );
    }

    // ==========================================================
    // 5. ACTIVER UN BUDGET
    // ==========================================================

    @PatchMapping("/{budgetId}/activate")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public BudgetResponse activateBudget(
            @PathVariable UUID budgetId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID tenantId = extractTenantId(jwt);

        return toResponse(
                budgetService.activateBudget(tenantId, budgetId)
        );
    }

    // ==========================================================
// 6. SUPPRIMER UN BUDGET
// ==========================================================

    @DeleteMapping("/{budgetId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBudget(
            @PathVariable UUID budgetId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID tenantId = extractTenantId(jwt);

        budgetService.deleteBudget(tenantId, budgetId);
    }


    // ==========================================================
    // 6. EXTRAIRE LE TENANT ID DEPUIS LE JWT
    // ==========================================================

    private UUID extractTenantId(Jwt jwt) {

        String tenantId = jwt.getClaimAsString("tenantId");

        if (tenantId == null || tenantId.isBlank()) {
            throw new AccessDeniedException("Tenant access required");
        }

        return UUID.fromString(tenantId);
    }

    // ==========================================================
    // 7. CONVERTIR BUDGET OVERVIEW EN BUDGET RESPONSE
    // ==========================================================

    private BudgetResponse toResponse(BudgetOverview overview) {

        var budget = overview.budget();

        return new BudgetResponse(

                // Identifiant du budget
                budget.getId(),

                // Informations du compte
                budget.getAccount().getId(),
                budget.getAccount().getName(),
                budget.getAccount().getCurrency(),

                // Informations de la catégorie
                budget.getCategory().getId(),
                budget.getCategory().getName(),

                // Informations financières
                budget.getMonth(),
                budget.getLimitAmount(),
                overview.spentAmount(),
                overview.remainingAmount(),
                overview.percentageUsed(),

                // Statut et date de création
                budget.isActive(),
                budget.getCreatedAt()
        );
    }
}
