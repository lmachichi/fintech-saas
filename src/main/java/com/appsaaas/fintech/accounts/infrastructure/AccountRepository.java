
package com.appsaaas.fintech.accounts.infrastructure;

// Entité Account.
import com.appsaaas.fintech.accounts.domain.Account;

// Spring Data JPA.
import org.springframework.data.jpa.repository.JpaRepository;

// Java.
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Repository pour accéder aux comptes.
public interface AccountRepository
        extends JpaRepository<Account, UUID> {

    // Récupérer tous les comptes d'un tenant.
    List<Account> findAllByTenant_Id(UUID tenantId);

    // Récupérer un compte appartenant à un tenant précis.
    Optional<Account> findByIdAndTenant_Id(
            UUID id,
            UUID tenantId
    );
}
