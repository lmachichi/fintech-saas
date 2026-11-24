
package com.appsaaas.fintech.categories.domain;

// ==========================================================
// 1. IMPORTATIONS
// ==========================================================

import com.appsaaas.fintech.tenants.domain.Tenant;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

// ==========================================================
// 2. ENTITÉ CATEGORY
// ==========================================================

@Entity
@Table(name = "categories")
public class Category {

    // Identifiant unique de la catégorie.
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Tenant propriétaire de la catégorie.
    // NULL signifie que la catégorie appartient au système.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;

    // Nom de la catégorie.
    @Column(nullable = false, length = 100)
    private String name;

    // Type : INCOME ou EXPENSE.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CategoryType type;

    // Indique si la catégorie est active.
    @Column(nullable = false)
    private boolean active = true;

    // Date de création.
    @Column(nullable = false)
    private LocalDateTime createdAt;

    // Constructeur obligatoire pour JPA.
    protected Category() {
    }

    // Constructeur utilisé pour créer une catégorie.
    public Category(
            Tenant tenant,
            String name,
            CategoryType type
    ) {
        this.tenant = tenant;
        this.name = name;
        this.type = type;
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }



    // Modifier le nom et le type de la catégorie.
    public void update(String name, CategoryType type) {
        this.name = name;
        this.type = type;
    }

    // Désactiver la catégorie.
    public void deactivate() {
        this.active = false;
    }

    // Réactiver la catégorie.
    public void activate() {
        this.active = true;
    }

    // ======================================================
    // GETTERS
    // ======================================================

    public UUID getId() {
        return id;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public String getName() {
        return name;
    }

    public CategoryType getType() {
        return type;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


}
