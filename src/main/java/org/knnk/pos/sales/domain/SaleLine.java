package org.knnk.pos.sales.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;
@Entity @Table(name="sale_lines")
public class SaleLine extends BaseEntity {
    @Column(name="sale_id", nullable=false) private UUID saleId;
    @Column(name="variant_id", nullable=false) private UUID variantId;
    @Column(nullable=false) private long quantity;
    @Column(name="unit_price", nullable=false, precision=19, scale=4) private BigDecimal unitPrice;
    @Column(name="line_total", nullable=false, precision=19, scale=4) private BigDecimal lineTotal;
    @Column(name="tax_amount", nullable=false, precision=19, scale=4) private BigDecimal taxAmount = BigDecimal.ZERO;
    @Column(name="unit_cost", nullable=false, precision=19, scale=4) private BigDecimal unitCost = BigDecimal.ZERO;
    public UUID getSaleId() { return saleId; } public void setSaleId(UUID saleId) { this.saleId = saleId; }
    public UUID getVariantId() { return variantId; } public void setVariantId(UUID variantId) { this.variantId = variantId; }
    public long getQuantity() { return quantity; } public void setQuantity(long quantity) { this.quantity = quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; } public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getLineTotal() { return lineTotal; } public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
    public BigDecimal getTaxAmount() { return taxAmount; } public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    public BigDecimal getUnitCost() { return unitCost; } public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }
}
