package com.appsaaas.fintech.transactions.application;

// Entités
import com.appsaaas.fintech.transactions.domain.FinancialTransaction;
import com.appsaaas.fintech.transactions.domain.TransactionType;
import com.appsaaas.fintech.tenants.domain.Tenant;
import com.appsaaas.fintech.accounts.domain.Account;
import com.appsaaas.fintech.categories.domain.Category;

// Repositories
import com.appsaaas.fintech.transactions.infrastructure.TransactionRepository;
import com.appsaaas.fintech.tenants.infrastructure.TenantRepository;
import com.appsaaas.fintech.accounts.infrastructure.AccountRepository;
import com.appsaaas.fintech.categories.infrastructure.CategoryRepository;

// Spring
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Java
import java.util.UUID;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.appsaaas.fintech.accounts.domain.AccountType;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final TenantRepository tenantRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;

    // Injection des dépendances par constructeur.
    public TransactionService(
            TransactionRepository transactionRepository,
            TenantRepository tenantRepository,
            AccountRepository accountRepository,
            CategoryRepository categoryRepository) {

        this.transactionRepository = transactionRepository;
        this.tenantRepository = tenantRepository;
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
    }

    public FinancialTransaction createTransaction(
            UUID tenantId,
            UUID accountId,
            UUID categoryId,
            TransactionType type,
            BigDecimal amount,
            String description,
            LocalDate transactionDate) {

        // 1. Vérifier que le tenant existe.
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Tenant not found"));

        // 2. Vérifier que le compte appartient au tenant.
        Account account = accountRepository
                .findByIdAndTenant_Id(accountId, tenantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Account not found"));

        // 3. Vérifier que la catégorie est accessible.
        Category category = categoryRepository
                .findByIdAndTenant_Id(categoryId, tenantId)
                .or(() -> categoryRepository.findByIdAndTenantIsNull(categoryId))
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));

        // 4. Vérifier que la catégorie est active.
        if (!category.isActive()) {
            throw new IllegalArgumentException("Category is inactive");
        }

        // 5. Vérifier que le type de catégorie correspond.
        if (category.getType() !=
                com.appsaaas.fintech.categories.domain.CategoryType.valueOf(type.name())) {
            throw new IllegalArgumentException(
                    "Category type does not match transaction type");
        }

        // 6. Vérifier que le montant est positif.
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Transaction amount must be greater than zero");
        }

        // 7. Vérifier que le compte est actif.
        if (account.getStatus() !=
                com.appsaaas.fintech.accounts.domain.AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Account is inactive");
        }

        // Les cartes de crédit seront gérées dans une fonctionnalité dédiée.
        if (account.getType() == AccountType.CREDIT_CARD) {
            throw new IllegalArgumentException(
                    "Credit card transactions are not supported yet"
            );
        }

        // 8. Mettre à jour le solde.
        if (type == TransactionType.INCOME) {
            account.addIncome(amount);
        } else {
            if (account.getCurrentBalance().compareTo(amount) < 0) {
                throw new IllegalArgumentException("Insufficient balance");
            }

            account.addExpense(amount);
        }

        // 9. Créer la transaction.
        FinancialTransaction transaction = new FinancialTransaction(
                tenant,
                account,
                category,
                type,
                amount,
                description,
                transactionDate
        );

        // 10. Enregistrer la transaction.
        return transactionRepository.save(transaction);
    }

    // Récupérer toutes les transactions d'un tenant.
    @Transactional(readOnly = true)
    public List<FinancialTransaction> getTransactions(UUID tenantId) {

        return transactionRepository.findAllByTenant_Id(tenantId);
    }


}