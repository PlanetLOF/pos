package org.knnk.pos.inventory.domain;
import jakarta.persistence.*;
import java.util.UUID;
import org.knnk.pos.common.domain.StoreScopedEntity;
@Entity @Table(name="stock_movements")
public class StockMovement extends StoreScopedEntity {
    @Column(name="variant_id", nullable=false) private UUID variantId;
    @Column(nullable=false) private long quantity; // positive in, negative out
    @Column(nullable=false, length=32) private String reason; // SALE, RETURN, RECEIPT, TRANSFER_IN, TRANSFER_OUT, ADJUSTMENT, STOCKTAKE
    @Column(name="reference_id") private UUID referenceId;
    public UUID getVariantId() { return variantId; } public void setVariantId(UUID variantId) { this.variantId = variantId; }
    public long getQuantity() { return quantity; } public void setQuantity(long quantity) { this.quantity = quantity; }
    public String getReason() { return reason; } public void setReason(String reason) { this.reason = reason; }
    public UUID getReferenceId() { return referenceId; } public void setReferenceId(UUID referenceId) { this.referenceId = referenceId; }
}
