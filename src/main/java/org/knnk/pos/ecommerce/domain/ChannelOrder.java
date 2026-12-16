package org.knnk.pos.ecommerce.domain;
import jakarta.persistence.*;
import java.math.BigDecimal; import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;
@Entity @Table(name="channel_orders")
public class ChannelOrder extends BaseEntity {
    @Column(name="channel_id", nullable=false) private UUID channelId;
    @Column(name="store_id") private UUID storeId;
    @Column(name="external_order_id", nullable=false) private String externalOrderId;
    @Column(nullable=false, length=32) private String status = "RECEIVED"; // RECEIVED, FULFILLED, CANCELLED
    @Column(name="total_amount", nullable=false, precision=19, scale=4) private BigDecimal totalAmount;
    @Column(nullable=false, length=3) private String currency = "USD";
    public UUID getChannelId() { return channelId; } public void setChannelId(UUID channelId) { this.channelId = channelId; }
    public UUID getStoreId() { return storeId; } public void setStoreId(UUID storeId) { this.storeId = storeId; }
    public String getExternalOrderId() { return externalOrderId; } public void setExternalOrderId(String externalOrderId) { this.externalOrderId = externalOrderId; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public BigDecimal getTotalAmount() { return totalAmount; } public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getCurrency() { return currency; } public void setCurrency(String currency) { this.currency = currency; }
}
