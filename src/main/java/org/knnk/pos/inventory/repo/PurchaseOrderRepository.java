package org.knnk.pos.inventory.repo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.inventory.domain.PurchaseOrder;
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, UUID> { java.util.List<PurchaseOrder> findByStoreId(java.util.UUID storeId); }
