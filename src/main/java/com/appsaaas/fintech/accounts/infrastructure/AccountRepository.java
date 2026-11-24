
package com.appsaaas.fintech.accounts.infrastructure;

// Entité Account.
import com.appsaaas.fintech.accounts.domain.Account;

// UUID utilisé pour rechercher un compte par son identifiant.
import java.util.UUID;

// JpaRepository fournit les opérations de base sur la base de données.
import org.springframework.data.jpa.repository.JpaRepository;

// Optional représente un résultat qui peut être absent.
import java.util.Optional;

// List représente une collection de comptes.
import java.util.List;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    // Recherche tous les comptes appartenant à un Tenant.
    List<Account> findAllByTenant_Id(UUID tenantId);

    // Recherche un compte par son identifiant et celui de son Tenant.
    Optional<Account> findByIdAndTenant_Id(UUID id, UUID tenantId);
}
