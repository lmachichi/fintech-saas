
package com.appsaaas.fintech.transactions.domain;

// Importations JPA.
import jakarta.persistence.*;

import com.appsaaas.fintech.tenants.domain.Tenant;
import com.appsaaas.fintech.accounts.domain.Account;
import com.appsaaas.fintech.categories.domain.Category;

// Importations Java.
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

// Entité persistée dans la base de données.
@Entity
@Table(name = "financial_transactions")
public class FinancialTransaction {

    // Identifiant unique de la transaction.
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Tenant propriétaire de la transaction.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    // Compte concerné par la transaction.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    // Catégorie de la transaction.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // Type : INCOME ou EXPENSE.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    // Montant de la transaction.
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    // Description facultative.
    @Column(length = 255)
    private String description;

    // Date réelle de l'opération.
    @Column(nullable = false)
    private LocalDate transactionDate;

    // Date de création dans le système.
    @Column(nullable = false)
    private LocalDateTime createdAt;

    // Constructeur utilisé par JPA.
    protected FinancialTransaction() {
    }

    // Constructeur utilisé par notre application.
    public FinancialTransaction(
            Tenant tenant,
            Account account,
            Category category,
            TransactionType type,
            BigDecimal amount,
            String description,
            LocalDate transactionDate) {

        this.tenant = tenant;
        this.account = account;
        this.category = category;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.transactionDate = transactionDate;
        this.createdAt = LocalDateTime.now();
    }

    // Modifier les informations d'une transaction existante.
    public void update(
            Account account,
            Category category,
            TransactionType type,
            BigDecimal amount,
            String description,
            LocalDate transactionDate) {

        this.account = account;
        this.category = category;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.transactionDate = transactionDate;
    }

    // Getters.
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

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
