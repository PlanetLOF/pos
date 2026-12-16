package org.knnk.pos.inventory.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;
@Entity @Table(name="purchase_order_lines")
public class PurchaseOrderLine extends BaseEntity {
    @Column(name="purchase_order_id", nullable=false) private UUID purchaseOrderId;
    @Column(name="variant_id", nullable=false) private UUID variantId;
    @Column(nullable=false) private long quantity;
    @Column(name="unit_cost", nullable=false, precision=19, scale=4) private BigDecimal unitCost;
    public UUID getPurchaseOrderId() { return purchaseOrderId; } public void setPurchaseOrderId(UUID purchaseOrderId) { this.purchaseOrderId = purchaseOrderId; }
    public UUID getVariantId() { return variantId; } public void setVariantId(UUID variantId) { this.variantId = variantId; }
    public long getQuantity() { return quantity; } public void setQuantity(long quantity) { this.quantity = quantity; }
    public BigDecimal getUnitCost() { return unitCost; } public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }
}
