package org.knnk.pos.accounting.repo;

import java.util.Optional;
import java.util.UUID;
import org.knnk.pos.accounting.domain.LedgerAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerAccountRepository extends JpaRepository<LedgerAccount, UUID> {
    Optional<LedgerAccount> findByCode(String code);
}
