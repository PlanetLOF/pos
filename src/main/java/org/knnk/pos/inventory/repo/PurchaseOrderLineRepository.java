package org.knnk.pos.inventory.repo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.inventory.domain.PurchaseOrderLine;
public interface PurchaseOrderLineRepository extends JpaRepository<PurchaseOrderLine, UUID> { java.util.List<PurchaseOrderLine> findByPurchaseOrderId(java.util.UUID purchaseOrderId); }
