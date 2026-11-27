
package com.appsaaas.fintech.accounts.domain;

// JPA : annotations pour transformer cette classe en table.
import jakarta.persistence.*;

// BigDecimal : représente les montants financiers.
import java.math.BigDecimal;

// UUID : identifiant unique du compte.
import java.util.UUID;

// LocalDateTime : date et heure de création.
import java.time.LocalDateTime;

// Tenant : propriétaire du compte.
import com.appsaaas.fintech.tenants.domain.Tenant;

@Entity
@Table(name = "accounts")
public class Account {

    // Identifiant unique du compte.
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Plusieurs comptes peuvent appartenir au même Tenant.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    // Nom du compte.
    @Column(nullable = false, length = 100)
    private String name;

    // Type du compte.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AccountType type;

    // Devise : BRL, EUR, USD...
    @Column(nullable = false, length = 3)
    private String currency;

    // Solde initial.
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal initialBalance;

    // Solde actuel.
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal currentBalance;

    // État du compte.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status = AccountStatus.ACTIVE;

    // Date de création.
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Constructeur utilisé par JPA.
    protected Account() {
    }

    // Constructeur utilisé pour créer un compte.
    public Account(
            Tenant tenant,
            String name,
            AccountType type,
            String currency,
            BigDecimal initialBalance
    ) {
        this.tenant = tenant;
        this.name = name;
        this.type = type;
        this.currency = currency;
        this.initialBalance = initialBalance;
        this.currentBalance = initialBalance;
        this.status = AccountStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
    }

    // Modifier le nom du compte.
    public void updateName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Account name is required"
            );
        }

        if (name.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Account name must not exceed 100 characters"
            );
        }

        this.name = name.trim();
    }

    // Désactiver le compte.
    public void deactivate() {
        this.status = AccountStatus.INACTIVE;
    }

    // Réactiver le compte.
    public void activate() {
        this.status = AccountStatus.ACTIVE;
    }

    // Ajouter un revenu au solde.
    public void addIncome(BigDecimal amount) {
        validateAmount(amount);
        this.currentBalance = this.currentBalance.add(amount);
    }

    // Enregistrer une dépense sur le compte.
    public void addExpense(BigDecimal amount) {
        validateAmount(amount);
        this.currentBalance = this.currentBalance.subtract(amount);
    }

    // Annuler l'effet d'un ancien revenu.
    public void reverseIncome(BigDecimal amount) {
        validateAmount(amount);
        this.currentBalance = this.currentBalance.subtract(amount);
    }

    // Annuler l'effet d'une ancienne dépense.
    public void reverseExpense(BigDecimal amount) {
        validateAmount(amount);
        this.currentBalance = this.currentBalance.add(amount);
    }

    // Vérifier qu'un montant est strictement positif.
    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero"
            );
        }
    }

    // Getters.
    public UUID getId() {
        return id;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public String getName() {
        return name;
    }

    public AccountType getType() {
        return type;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
