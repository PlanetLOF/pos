package org.knnk.pos.inventory.domain;
import jakarta.persistence.*;
import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;
@Entity @Table(name="stock_transfers")
public class StockTransfer extends BaseEntity {
    @Column(name="from_store_id", nullable=false) private UUID fromStoreId;
    @Column(name="to_store_id", nullable=false) private UUID toStoreId;
    @Column(nullable=false, length=32) private String status = "DRAFT"; // DRAFT, IN_TRANSIT, RECEIVED, CANCELLED
    public UUID getFromStoreId() { return fromStoreId; } public void setFromStoreId(UUID fromStoreId) { this.fromStoreId = fromStoreId; }
    public UUID getToStoreId() { return toStoreId; } public void setToStoreId(UUID toStoreId) { this.toStoreId = toStoreId; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
}
