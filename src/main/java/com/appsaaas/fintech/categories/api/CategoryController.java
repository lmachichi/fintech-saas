
package com.appsaaas.fintech.categories.api;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

import com.appsaaas.fintech.categories.api.dto.CreateCategoryRequest;
import com.appsaaas.fintech.categories.api.dto.CategoryResponse;

import com.appsaaas.fintech.categories.application.CategoryService;
import com.appsaaas.fintech.categories.domain.Category;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.AccessDeniedException;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import com.appsaaas.fintech.categories.api.dto.UpdateCategoryRequest;

// ==========================================================
// 2. CATEGORY CONTROLLER
// ==========================================================

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    // Service des catégories.
    private final CategoryService categoryService;

    // Injection du Service.
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // ======================================================
    // 3. CRÉER UNE CATÉGORIE
    // ======================================================

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public CategoryResponse createCategory(
            @Valid @RequestBody CreateCategoryRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        // Récupérer le tenantId depuis le JWT.
        UUID tenantId = extractTenantId(jwt);

        // Appeler le Service.
        Category category = categoryService.createCategory(
                tenantId,
                request.name(),
                request.type()
        );

        // Transformer l'entité en DTO.
        return toResponse(category);
    }

    // ======================================================
    // 4. RÉCUPÉRER LES CATÉGORIES
    // ======================================================

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN', 'USER')")
    public List<CategoryResponse> getCategories(
            @AuthenticationPrincipal Jwt jwt
    ) {

        // Récupérer le tenantId depuis le JWT.
        UUID tenantId = extractTenantId(jwt);

        // Récupérer les catégories.
        List<Category> categories =
                categoryService.getCategories(tenantId);

        // Transformer les entités en DTO.
        return categories.stream()
                .map(this::toResponse)
                .toList();
    }

    // ======================================================
    // 5. EXTRAIRE LE TENANT ID DU JWT
    // ======================================================

    private UUID extractTenantId(Jwt jwt) {

        String tenantId = jwt.getClaimAsString("tenantId");

        if (tenantId == null || tenantId.isBlank()) {
            throw new AccessDeniedException(
                    "Tenant access required"
            );
        }

        return UUID.fromString(tenantId);
    }

    // ======================================================
    // 6. TRANSFORMER CATEGORY EN CATEGORY RESPONSE
    // ======================================================

    private CategoryResponse toResponse(Category category) {

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getType(),
                category.isActive(),
                category.getTenant() == null,
                category.getCreatedAt()
        );
    }


    // ======================================================
    // 7. MODIFIER UNE CATÉGORIE
    // ======================================================

    @PutMapping("/{categoryId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public CategoryResponse updateCategory(

            // Identifiant de la catégorie dans l'URL.
            @PathVariable UUID categoryId,

            // Nouvelles informations envoyées par Postman.
            @Valid @RequestBody UpdateCategoryRequest request,

            // JWT de l'utilisateur connecté.
            @AuthenticationPrincipal Jwt jwt
    ) {

        // Récupérer le tenantId depuis le JWT.
        UUID tenantId = extractTenantId(jwt);

        // Appeler le Service.
        Category category = categoryService.updateCategory(
                tenantId,
                categoryId,
                request.name(),
                request.type()
        );

        // Retourner la catégorie modifiée.
        return toResponse(category);
    }

    // Désactiver une catégorie.
    @PatchMapping("/{categoryId}/deactivate")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public CategoryResponse deactivateCategory(
            @PathVariable UUID categoryId,
            @AuthenticationPrincipal Jwt jwt) {

        UUID tenantId = extractTenantId(jwt);

        Category category = categoryService.deactivateCategory(
                tenantId,
                categoryId
        );

        return toResponse(category);
    }

    // Réactiver une catégorie.
    @PatchMapping("/{categoryId}/activate")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public CategoryResponse activateCategory(
            @PathVariable UUID categoryId,
            @AuthenticationPrincipal Jwt jwt) {

        UUID tenantId = extractTenantId(jwt);

        Category category = categoryService.activateCategory(
                tenantId,
                categoryId
        );

        return toResponse(category);
    }
}
