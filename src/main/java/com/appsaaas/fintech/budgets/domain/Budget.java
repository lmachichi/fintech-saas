
package com.appsaaas.fintech.budgets.domain;

import com.appsaaas.fintech.accounts.domain.Account;
import com.appsaaas.fintech.categories.domain.Category;
import com.appsaaas.fintech.categories.domain.CategoryType;
import com.appsaaas.fintech.tenants.domain.Tenant;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
        name = "budgets",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_budgets_tenant_account_category_month",
                columnNames = {
                        "tenant_id",
                        "account_id",
                        "category_id",
                        "budget_month"
                }
        )
)
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "budget_month", nullable = false)
    private LocalDate month;

    @Column(name = "limit_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal limitAmount;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Budget() {
    }

    public Budget(
            Tenant tenant,
            Account account,
            Category category,
            LocalDate month,
            BigDecimal limitAmount
    ) {
        this.tenant = Objects.requireNonNull(tenant, "Le tenant est obligatoire");
        this.account = Objects.requireNonNull(account, "Le compte est obligatoire");
        this.category = Objects.requireNonNull(category, "La catégorie est obligatoire");
        this.month = Objects.requireNonNull(month, "Le mois est obligatoire");
        this.limitAmount = Objects.requireNonNull(limitAmount, "Le montant limite est obligatoire");

        if (account.getTenant() == null
                || !account.getTenant().getId().equals(tenant.getId())) {
            throw new IllegalArgumentException("Le compte n'appartient pas à ce tenant");
        }

        if (category.getType() != CategoryType.EXPENSE) {
            throw new IllegalArgumentException(
                    "Un budget doit utiliser une catégorie de dépenses"
            );
        }

        Tenant categoryTenant = category.getTenant();

        if (categoryTenant != null
                && !categoryTenant.getId().equals(tenant.getId())) {
            throw new IllegalArgumentException(
                    "La catégorie n'appartient pas à ce tenant"
            );
        }

        if (month.getDayOfMonth() != 1) {
            throw new IllegalArgumentException(
                    "Le mois doit être représenté par son premier jour"
            );
        }

        if (limitAmount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Le montant limite doit être supérieur à zéro"
            );
        }

        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    public void updateLimitAmount(BigDecimal limitAmount) {
        Objects.requireNonNull(limitAmount, "Le montant limite est obligatoire");

        if (limitAmount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Le montant limite doit être supérieur à zéro"
            );
        }

        this.limitAmount = limitAmount;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    public UUID getId() {
        return id;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public Account getAccount() {
        return account;
    }

    public Category getCategory() {
        return category;
    }

    public LocalDate getMonth() {
        return month;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
