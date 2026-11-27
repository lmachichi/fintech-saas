
package com.appsaaas.fintech.categories.api;

// DTOs.
import com.appsaaas.fintech.categories.api.dto.CreateCategoryRequest;
import com.appsaaas.fintech.categories.api.dto.UpdateCategoryRequest;
import com.appsaaas.fintech.categories.api.dto.CategoryResponse;

// Service et entité.
import com.appsaaas.fintech.categories.application.CategoryService;
import com.appsaaas.fintech.categories.domain.Category;

// Validation.
import jakarta.validation.Valid;

// Spring HTTP.
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

// Spring Security.
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

// Spring Web.
import org.springframework.web.bind.annotation.*;

// Java.
import java.util.List;
import java.util.UUID;

/**
 * Contrôleur REST responsable de la gestion des catégories.
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    // Injection du service.
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // ======================================================
    // 1. CRÉER UNE CATÉGORIE
    // ======================================================

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public CategoryResponse createCategory(
            @Valid @RequestBody CreateCategoryRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID tenantId = extractTenantId(jwt);

        Category category = categoryService.createCategory(
                tenantId,
                request.name(),
                request.type()
        );

        return toResponse(category);
    }

    // ======================================================
    // 2. RÉCUPÉRER LES CATÉGORIES
    // ======================================================

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN', 'USER')")
    public List<CategoryResponse> getCategories(
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID tenantId = extractTenantId(jwt);

        List<Category> categories =
                categoryService.getCategories(tenantId);

        return categories.stream()
                .map(this::toResponse)
                .toList();
    }

    // ======================================================
    // 3. MODIFIER UNE CATÉGORIE
    // ======================================================

    @PutMapping("/{categoryId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public CategoryResponse updateCategory(
            @PathVariable UUID categoryId,
            @Valid @RequestBody UpdateCategoryRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID tenantId = extractTenantId(jwt);

        Category category = categoryService.updateCategory(
                tenantId,
                categoryId,
                request.name(),
                request.type()
        );

        return toResponse(category);
    }

    // ======================================================
    // 4. DÉSACTIVER UNE CATÉGORIE
    // ======================================================

    @PatchMapping("/{categoryId}/deactivate")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public CategoryResponse deactivateCategory(
            @PathVariable UUID categoryId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID tenantId = extractTenantId(jwt);

        Category category = categoryService.deactivateCategory(
                tenantId,
                categoryId
        );

        return toResponse(category);
    }

    // ======================================================
    // 5. RÉACTIVER UNE CATÉGORIE
    // ======================================================

    @PatchMapping("/{categoryId}/activate")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public CategoryResponse activateCategory(
            @PathVariable UUID categoryId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID tenantId = extractTenantId(jwt);

        Category category = categoryService.activateCategory(
                tenantId,
                categoryId
        );

        return toResponse(category);
    }

    // ======================================================
    // 6. SUPPRIMER UNE CATÉGORIE
    // ======================================================

    @DeleteMapping("/{categoryId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable UUID categoryId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID tenantId = extractTenantId(jwt);

        categoryService.deleteCategory(
                tenantId,
                categoryId
        );

        // HTTP 204 : suppression effectuée sans contenu.
        return ResponseEntity.noContent().build();
    }

    // ======================================================
    // 7. EXTRAIRE LE TENANT ID DU JWT
    // ======================================================

    private UUID extractTenantId(Jwt jwt) {

        if (jwt == null) {
            throw new AccessDeniedException(
                    "Authentication required"
            );
        }

        String tenantId = jwt.getClaimAsString("tenantId");

        if (tenantId == null || tenantId.isBlank()) {
            throw new AccessDeniedException(
                    "Tenant access required"
            );
        }

        try {
            return UUID.fromString(tenantId);
        } catch (IllegalArgumentException exception) {
            throw new AccessDeniedException(
                    "Invalid tenant identifier"
            );
        }
    }

    // ======================================================
    // 8. TRANSFORMER CATEGORY EN CATEGORY RESPONSE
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
}
