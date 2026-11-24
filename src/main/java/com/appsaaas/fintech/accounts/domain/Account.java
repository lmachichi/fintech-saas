
package com.appsaaas.fintech.accounts.domain;

// JPA : annotations pour transformer cette classe
// en table dans la base de données.
import jakarta.persistence.*;

// BigDecimal : représente les montants financiers
// avec une précision adaptée à l'argent.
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

    // Nom du compte : par exemple "Compte principal".
    @Column(nullable = false, length = 100)
    private String name;

    // Type du compte : BANK, CASH, SAVINGS ou CREDIT_CARD.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AccountType type;

    // Devise : par exemple BRL, EUR ou USD.
    @Column(nullable = false, length = 3)
    private String currency;

    // Solde initial au moment de la création.
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal initialBalance;

    // Solde actuel, qui évoluera avec les opérations financières.
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal currentBalance;

    // État du compte : ACTIVE ou INACTIVE.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status = AccountStatus.ACTIVE;

    // Date de création du compte.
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

    // Ajouter un revenu au solde du compte.
    public void addIncome(BigDecimal amount) {
        this.currentBalance = this.currentBalance.add(amount);
    }

    // Enregistrer une dépense sur le compte.
    public void addExpense(BigDecimal amount) {
        this.currentBalance = this.currentBalance.subtract(amount);
    }

    // Getters : permettent de lire les informations.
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
