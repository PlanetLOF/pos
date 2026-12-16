package org.knnk.pos.loyalty.domain;
import jakarta.persistence.*;
import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;
@Entity @Table(name="loyalty_accounts")
public class LoyaltyAccount extends BaseEntity {
    @Column(name="customer_id", nullable=false, unique=true) private UUID customerId;
    @Column(nullable=false) private long points = 0;
    @Column(nullable=false, length=32) private String tier = "BRONZE";
    public UUID getCustomerId() { return customerId; } public void setCustomerId(UUID customerId) { this.customerId = customerId; }
    public long getPoints() { return points; } public void setPoints(long points) { this.points = points; }
    public String getTier() { return tier; } public void setTier(String tier) { this.tier = tier; }
}
