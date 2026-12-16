package org.knnk.pos.inventory.repo;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.knnk.pos.inventory.domain.StockLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StockLevelRepository extends JpaRepository<StockLevel, UUID> {
    List<StockLevel> findByStoreId(UUID storeId);
    Optional<StockLevel> findByStoreIdAndVariantId(UUID storeId, UUID variantId);

    /** Row lock so concurrent sales cannot oversell the same stock record. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StockLevel s where s.storeId = :storeId and s.variantId = :variantId")
    Optional<StockLevel> findByStoreIdAndVariantIdForUpdate(@Param("storeId") UUID storeId, @Param("variantId") UUID variantId);
}
