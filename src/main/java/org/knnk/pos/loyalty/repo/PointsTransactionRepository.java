package org.knnk.pos.loyalty.repo;

import java.util.List;
import java.util.UUID;
import org.knnk.pos.loyalty.domain.PointsTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PointsTransactionRepository extends JpaRepository<PointsTransaction, UUID> {
    List<PointsTransaction> findByLoyaltyAccountId(UUID loyaltyAccountId);
    boolean existsByLoyaltyAccountIdAndReferenceIdAndType(UUID loyaltyAccountId, UUID referenceId, String type);
}
