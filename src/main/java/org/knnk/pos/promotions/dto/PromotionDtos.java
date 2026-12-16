package org.knnk.pos.promotions.dto;
import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal; import java.time.OffsetDateTime; import java.util.UUID;
public class PromotionDtos {
    public record CreatePromotionRequest(@NotNull UUID storeId, @NotBlank String name, @NotBlank String type, @NotNull BigDecimal value, OffsetDateTime startsAt, OffsetDateTime endsAt) {}
    public record PromotionResponse(UUID id, UUID storeId, String name, String type, BigDecimal value, OffsetDateTime startsAt, OffsetDateTime endsAt, boolean active) {}
    public record CreateCouponRequest(@NotBlank String code, @NotNull UUID promotionId, Integer maxRedemptions) {}
    public record CouponResponse(UUID id, String code, UUID promotionId, Integer maxRedemptions, int redeemedCount, boolean active) {}
}
