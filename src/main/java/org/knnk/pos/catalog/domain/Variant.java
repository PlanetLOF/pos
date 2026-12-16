package org.knnk.pos.catalog.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;

@Entity
@Table(name = "variants")
public class Variant extends BaseEntity {
    @Column(name = "product_id", nullable = false)
    private UUID productId;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal price;
    @Column(nullable = false, length = 3)
    private String currency = "USD";
    @Column(name = "tax_rate_id")
    private UUID taxRateId;
    @Column(name = "unit_cost", nullable = false, precision = 19, scale = 4)
    private java.math.BigDecimal unitCost = java.math.BigDecimal.ZERO;
    public UUID getProductId() { return productId; } public void setProductId(UUID productId) { this.productId = productId; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public BigDecimal getPrice() { return price; } public void setPrice(BigDecimal price) { this.price = price; }
    public String getCurrency() { return currency; } public void setCurrency(String currency) { this.currency = currency; }
    public UUID getTaxRateId() { return taxRateId; } public void setTaxRateId(UUID taxRateId) { this.taxRateId = taxRateId; }
    public java.math.BigDecimal getUnitCost() { return unitCost; } public void setUnitCost(java.math.BigDecimal unitCost) { this.unitCost = unitCost; }
}
