package org.knnk.pos.loyalty.repo;
import java.util.Optional; import java.util.UUID; import org.springframework.data.jpa.repository.JpaRepository; import org.knnk.pos.loyalty.domain.LoyaltyAccount;
public interface LoyaltyAccountRepository extends JpaRepository<LoyaltyAccount, UUID> { Optional<LoyaltyAccount> findByCustomerId(UUID customerId); }
