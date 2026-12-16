package org.knnk.pos.inventory.domain;
import jakarta.persistence.*;
import java.util.UUID;
import org.knnk.pos.common.domain.StoreScopedEntity;
@Entity @Table(name="stock_levels", uniqueConstraints=@UniqueConstraint(name="uk_stock_store_variant", columnNames={"store_id","variant_id"}))
public class StockLevel extends StoreScopedEntity {
    @Column(name="variant_id", nullable=false) private UUID variantId;
    @Column(name="on_hand", nullable=false) private long onHand;
    @Column(name="reserved", nullable=false) private long reserved;
    public UUID getVariantId() { return variantId; } public void setVariantId(UUID variantId) { this.variantId = variantId; }
    public long getOnHand() { return onHand; } public void setOnHand(long onHand) { this.onHand = onHand; }
    public long getReserved() { return reserved; } public void setReserved(long reserved) { this.reserved = reserved; }
}
