
package com.appsaaas.fintech.accounts.application;

// Entité Account.
import com.appsaaas.fintech.accounts.domain.Account;

// Repository.
import com.appsaaas.fintech.accounts.infrastructure.AccountRepository;

// Tenant.
import com.appsaaas.fintech.tenants.domain.Tenant;
import com.appsaaas.fintech.tenants.infrastructure.TenantRepository;

// Types financiers.
import com.appsaaas.fintech.accounts.domain.AccountType;

// BigDecimal pour les montants.
import java.math.BigDecimal;

// UUID pour les identifiants.
import java.util.UUID;

// Liste de comptes.
import java.util.List;

// Spring.
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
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

    // Créer un compte pour un Tenant.
    @Transactional
    public Account createAccount(
            UUID tenantId,
            String name,
            AccountType type,
            String currency,
            BigDecimal initialBalance
    ) {

        // Vérifier que le Tenant existe.
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Tenant not found")
                );

        // Construire le compte.
        Account account = new Account(
                tenant,
                name,
                type,
                currency,
                initialBalance
        );

        // Enregistrer le compte dans MySQL.
        return accountRepository.save(account);
    }

    // Récupérer les comptes d'un Tenant.
    @Transactional(readOnly = true)
    public List<Account> getAccounts(UUID tenantId) {

        return accountRepository.findAllByTenant_Id(tenantId);
    }
}
