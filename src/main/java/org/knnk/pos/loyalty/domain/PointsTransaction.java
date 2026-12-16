package org.knnk.pos.loyalty.domain;
import jakarta.persistence.*;
import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;
@Entity @Table(name="points_transactions")
public class PointsTransaction extends BaseEntity {
    @Column(name="loyalty_account_id", nullable=false) private UUID loyaltyAccountId;
    @Column(nullable=false) private long points; // +earn, -redeem
    @Column(nullable=false, length=32) private String type; // EARN, REDEEM, ADJUST
    @Column(name="reference_id") private UUID referenceId;
    public UUID getLoyaltyAccountId() { return loyaltyAccountId; } public void setLoyaltyAccountId(UUID loyaltyAccountId) { this.loyaltyAccountId = loyaltyAccountId; }
    public long getPoints() { return points; } public void setPoints(long points) { this.points = points; }
    public String getType() { return type; } public void setType(String type) { this.type = type; }
    public UUID getReferenceId() { return referenceId; } public void setReferenceId(UUID referenceId) { this.referenceId = referenceId; }
}
