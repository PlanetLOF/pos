package org.knnk.pos.catalog.domain;
import jakarta.persistence.*;
import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;
@Entity
@Table(name = "rfid_tags")
public class RfidTag extends BaseEntity {
    @Column(name = "variant_id", nullable = false)
    private UUID variantId;
    @Column(name = "epc", nullable = false, unique = true, length = 128)
    private String epc;
    @Column(nullable = false, length = 32)
    private String status = "ACTIVE"; // ACTIVE, SOLD, LOST, DECOMMISSIONED
    public UUID getVariantId() { return variantId; } public void setVariantId(UUID variantId) { this.variantId = variantId; }
    public String getEpc() { return epc; } public void setEpc(String epc) { this.epc = epc; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
}
