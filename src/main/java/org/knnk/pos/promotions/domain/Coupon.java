package org.knnk.pos.promotions.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;
@Entity @Table(name="coupons")
public class Coupon extends BaseEntity {
    @Column(nullable=false, unique=true, length=64) private String code;
    @Column(name="promotion_id", nullable=false) private UUID promotionId;
    @Column(name="max_redemptions") private Integer maxRedemptions;
    @Column(name="redeemed_count", nullable=false) private int redeemedCount = 0;
    @Column(nullable=false) private boolean active = true;
    public String getCode() { return code; } public void setCode(String code) { this.code = code; }
    public UUID getPromotionId() { return promotionId; } public void setPromotionId(UUID promotionId) { this.promotionId = promotionId; }
    public Integer getMaxRedemptions() { return maxRedemptions; } public void setMaxRedemptions(Integer maxRedemptions) { this.maxRedemptions = maxRedemptions; }
    public int getRedeemedCount() { return redeemedCount; } public void setRedeemedCount(int redeemedCount) { this.redeemedCount = redeemedCount; }
    public boolean isActive() { return active; } public void setActive(boolean active) { this.active = active; }
}
