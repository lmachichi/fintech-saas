
package com.appsaaas.fintech.transactions.application;

// Entités.
import com.appsaaas.fintech.transactions.domain.FinancialTransaction;
import com.appsaaas.fintech.transactions.domain.TransactionType;
import com.appsaaas.fintech.tenants.domain.Tenant;
import com.appsaaas.fintech.accounts.domain.Account;
import com.appsaaas.fintech.categories.domain.Category;
import com.appsaaas.fintech.accounts.domain.AccountType;
import com.appsaaas.fintech.accounts.domain.AccountStatus;
import com.appsaaas.fintech.categories.domain.CategoryType;

// Repositories.
import com.appsaaas.fintech.transactions.infrastructure.TransactionRepository;
import com.appsaaas.fintech.tenants.infrastructure.TenantRepository;
import com.appsaaas.fintech.accounts.infrastructure.AccountRepository;
import com.appsaaas.fintech.categories.infrastructure.CategoryRepository;

// Spring.
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Java.
import java.util.UUID;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;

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

    // Créer une transaction.
    public FinancialTransaction createTransaction(
            UUID tenantId,
            UUID accountId,
            UUID categoryId,
            TransactionType type,
            BigDecimal amount,
            String description,
            LocalDate transactionDate) {

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Tenant not found"));

        Account account = findAccount(accountId, tenantId);

        Category category = findCategory(categoryId, tenantId);

        validateCategory(category, type);
        validateAmount(amount);
        validateAccount(account);

        applyBalanceEffect(account, type, amount);

        FinancialTransaction transaction = new FinancialTransaction(
                tenant,
                account,
                category,
                type,
                amount,
                description,
                transactionDate
        );

        return transactionRepository.save(transaction);
    }

    // Modifier une transaction existante.
    public FinancialTransaction updateTransaction(
            UUID tenantId,
            UUID transactionId,
            UUID accountId,
            UUID categoryId,
            TransactionType newType,
            BigDecimal newAmount,
            String newDescription,
            LocalDate newTransactionDate) {

        // 1. Retrouver la transaction du tenant.
        FinancialTransaction transaction = transactionRepository
                .findAllByTenant_Id(tenantId)
                .stream()
                .filter(item -> item.getId().equals(transactionId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Transaction not found"));

        // 2. Récupérer l'ancien compte et les anciennes informations.
        Account oldAccount = transaction.getAccount();
        TransactionType oldType = transaction.getType();
        BigDecimal oldAmount = transaction.getAmount();

        // 3. Récupérer le nouveau compte et la nouvelle catégorie.
        Account newAccount = findAccount(accountId, tenantId);
        Category newCategory = findCategory(categoryId, tenantId);

        // 4. Valider les nouvelles informations.
        validateCategory(newCategory, newType);
        validateAmount(newAmount);
        validateAccount(newAccount);

        if (newAccount.getType() == AccountType.CREDIT_CARD) {
            throw new IllegalArgumentException(
                    "Credit card transactions are not supported yet"
            );
        }

        // 5. Annuler l'ancien effet financier.
        reverseBalanceEffect(oldAccount, oldType, oldAmount);

        // 6. Vérifier et appliquer le nouvel effet financier.
        applyBalanceEffect(newAccount, newType, newAmount);

        // 7. Modifier la transaction existante.
        transaction.update(
                newAccount,
                newCategory,
                newType,
                newAmount,
                newDescription,
                newTransactionDate
        );

        // 8. Enregistrer les modifications.
        return transactionRepository.save(transaction);
    }

    // ========================================
    // SUPPRIMER UNE TRANSACTION
    // ========================================

    public void deleteTransaction(
            UUID tenantId,
            UUID transactionId) {

        // 1. Retrouver la transaction appartenant au tenant.
        FinancialTransaction transaction = transactionRepository
                .findAllByTenant_Id(tenantId)
                .stream()
                .filter(item -> item.getId().equals(transactionId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Transaction not found"));

        // 2. Récupérer le compte et les informations financières.
        Account account = transaction.getAccount();

        TransactionType type = transaction.getType();

        BigDecimal amount = transaction.getAmount();

        // 3. Annuler l'effet financier de la transaction.
        reverseBalanceEffect(account, type, amount);

        // 4. Supprimer la transaction de la base de données.
        transactionRepository.delete(transaction);
    }

    // Rechercher un compte appartenant au tenant.
    private Account findAccount(UUID accountId, UUID tenantId) {

        return accountRepository.findByIdAndTenant_Id(accountId, tenantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Account not found"));
    }

    // Rechercher une catégorie personnelle ou système.
    private Category findCategory(UUID categoryId, UUID tenantId) {

        return categoryRepository
                .findByIdAndTenant_Id(categoryId, tenantId)
                .or(() ->
                        categoryRepository.findByIdAndTenantIsNull(categoryId))
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));
    }

    // Vérifier la catégorie et son type.
    private void validateCategory(
            Category category,
            TransactionType type) {

        if (!category.isActive()) {
            throw new IllegalArgumentException("Category is inactive");
        }

        if (category.getType() != CategoryType.valueOf(type.name())) {
            throw new IllegalArgumentException(
                    "Category type does not match transaction type");
        }
    }

    // Vérifier que le montant est positif.
    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Transaction amount must be greater than zero");
        }
    }

    // Vérifier que le compte peut recevoir une transaction.
    private void validateAccount(Account account) {

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Account is inactive");
        }

        if (account.getType() == AccountType.CREDIT_CARD) {
            throw new IllegalArgumentException(
                    "Credit card transactions are not supported yet"
            );
        }
    }

    // Appliquer l'effet d'une nouvelle transaction.
    private void applyBalanceEffect(
            Account account,
            TransactionType type,
            BigDecimal amount) {

        if (type == TransactionType.INCOME) {

            account.addIncome(amount);

        } else {

            if (account.getCurrentBalance().compareTo(amount) < 0) {
                throw new IllegalArgumentException("Insufficient balance");
            }

            account.addExpense(amount);
        }
    }

    // Annuler l'effet d'une ancienne transaction.
    private void reverseBalanceEffect(
            Account account,
            TransactionType type,
            BigDecimal amount) {

        if (type == TransactionType.INCOME) {

            account.reverseIncome(amount);

        } else {

            account.reverseExpense(amount);
        }

        // Ne pas accepter un solde négatif après correction.
        if (account.getCurrentBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Transaction modification would create a negative balance"
            );
        }
    }

    // Récupérer toutes les transactions d'un tenant.
    @Transactional(readOnly = true)
    public List<FinancialTransaction> getTransactions(UUID tenantId) {

        return transactionRepository.findAllByTenant_Id(tenantId);
    }
}
