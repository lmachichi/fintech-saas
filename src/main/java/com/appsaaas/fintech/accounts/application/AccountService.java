
package com.appsaaas.fintech.accounts.application;

// Entité Account.
import com.appsaaas.fintech.accounts.domain.Account;

// Types financiers.
import com.appsaaas.fintech.accounts.domain.AccountType;

// Repository.
import com.appsaaas.fintech.accounts.infrastructure.AccountRepository;

// Tenant.
import com.appsaaas.fintech.tenants.domain.Tenant;
import com.appsaaas.fintech.tenants.infrastructure.TenantRepository;

// Spring.
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Java.
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;
    private final TenantRepository tenantRepository;

    // Injection des dépendances par constructeur.
    public AccountService(
            AccountRepository accountRepository,
            TenantRepository tenantRepository
    ) {
        this.accountRepository = accountRepository;
        this.tenantRepository = tenantRepository;
    }

    // ======================================================
    // 1. CRÉER UN COMPTE
    // ======================================================

    public Account createAccount(
            UUID tenantId,
            String name,
            AccountType type,
            String currency,
            BigDecimal initialBalance
    ) {

        // Vérifier que le tenant existe.
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Tenant not found")
                );

        // Normaliser le nom.
        String normalizedName = normalizeName(name);

        // Normaliser la devise.
        String normalizedCurrency = normalizeCurrency(currency);

        // Vérifier le solde initial.
        if (initialBalance == null
                || initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Initial balance cannot be negative"
            );
        }

        // Construire le compte.
        Account account = new Account(
                tenant,
                normalizedName,
                type,
                normalizedCurrency,
                initialBalance
        );

        // Enregistrer dans MySQL.
        return accountRepository.save(account);
    }

    // ======================================================
    // 2. AFFICHER LES COMPTES
    // ======================================================

    @Transactional(readOnly = true)
    public List<Account> getAccounts(UUID tenantId) {

        ensureTenantExists(tenantId);

        return accountRepository.findAllByTenant_Id(tenantId);
    }

    // ======================================================
    // 3. MODIFIER UN COMPTE
    // ======================================================

    public Account updateAccount(
            UUID tenantId,
            UUID accountId,
            String name
    ) {

        // Vérifier que le compte appartient au tenant.
        Account account = findTenantAccount(tenantId, accountId);

        // Modifier le nom.
        account.updateName(normalizeName(name));

        // Sauvegarder.
        return accountRepository.save(account);
    }

    // ======================================================
    // 4. DÉSACTIVER UN COMPTE
    // ======================================================

    public Account deactivateAccount(
            UUID tenantId,
            UUID accountId
    ) {

        Account account = findTenantAccount(tenantId, accountId);

        account.deactivate();

        return accountRepository.save(account);
    }

    // ======================================================
    // 5. RÉACTIVER UN COMPTE
    // ======================================================

    public Account activateAccount(
            UUID tenantId,
            UUID accountId
    ) {

        Account account = findTenantAccount(tenantId, accountId);

        account.activate();

        return accountRepository.save(account);
    }

    // ======================================================
    // 6. RECHERCHER UN COMPTE DU TENANT
    // ======================================================

    private Account findTenantAccount(
            UUID tenantId,
            UUID accountId
    ) {

        ensureTenantExists(tenantId);

        return accountRepository
                .findByIdAndTenant_Id(accountId, tenantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Account not found")
                );
    }

    // ======================================================
    // 7. VÉRIFIER LE TENANT
    // ======================================================

    private void ensureTenantExists(UUID tenantId) {

        if (!tenantRepository.existsById(tenantId)) {
            throw new IllegalArgumentException("Tenant not found");
        }
    }

    // ======================================================
    // 8. NORMALISER LE NOM
    // ======================================================

    private String normalizeName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Account name is required"
            );
        }

        String normalizedName = name.trim();

        if (normalizedName.length() > 100) {
            throw new IllegalArgumentException(
                    "Account name must not exceed 100 characters"
            );
        }

        return normalizedName;
    }

    // ======================================================
    // 9. NORMALISER LA DEVISE
    // ======================================================

    private String normalizeCurrency(String currency) {

        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException(
                    "Currency is required"
            );
        }

        String normalizedCurrency = currency.trim().toUpperCase();

        if (!normalizedCurrency.matches("^[A-Z]{3}$")) {
            throw new IllegalArgumentException(
                    "Currency must contain exactly 3 letters"
            );
        }

        return normalizedCurrency;
    }
}
