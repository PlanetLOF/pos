package org.knnk.pos.inventory.repo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.inventory.domain.StockMovement;
public interface StockMovementRepository extends JpaRepository<StockMovement, UUID> { org.springframework.data.domain.Page<StockMovement> findByStoreId(java.util.UUID storeId, org.springframework.data.domain.Pageable pageable); }
