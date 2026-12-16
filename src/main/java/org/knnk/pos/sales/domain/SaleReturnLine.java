package org.knnk.pos.sales.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;

@Entity
@Table(name = "sale_return_lines")
public class SaleReturnLine extends BaseEntity {

    @Column(name = "sale_return_id", nullable = false)
    private UUID saleReturnId;

    @Column(name = "variant_id", nullable = false)
    private UUID variantId;

    @Column(nullable = false)
    private long quantity;

    public UUID getSaleReturnId() { return saleReturnId; }
    public void setSaleReturnId(UUID saleReturnId) { this.saleReturnId = saleReturnId; }
    public UUID getVariantId() { return variantId; }
    public void setVariantId(UUID variantId) { this.variantId = variantId; }
    public long getQuantity() { return quantity; }
    public void setQuantity(long quantity) { this.quantity = quantity; }
}
