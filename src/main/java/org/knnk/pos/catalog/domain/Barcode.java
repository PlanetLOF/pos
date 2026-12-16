package org.knnk.pos.catalog.domain;
import jakarta.persistence.*;
import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;
@Entity
@Table(name = "barcodes")
public class Barcode extends BaseEntity {
    @Column(name = "variant_id", nullable = false)
    private UUID variantId;
    @Column(nullable = false, unique = true, length = 64)
    private String value;
    public UUID getVariantId() { return variantId; } public void setVariantId(UUID variantId) { this.variantId = variantId; }
    public String getValue() { return value; } public void setValue(String value) { this.value = value; }
}
