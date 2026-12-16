package org.knnk.pos.ecommerce.dto;
import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
public class EcommerceDtos {
    public record CreateChannelRequest(@NotBlank String name, @NotBlank String type) {}
    public record ChannelResponse(UUID id, String name, String type, boolean active) {}
    public record CreateChannelOrderRequest(@NotNull UUID channelId, UUID storeId, @NotBlank String externalOrderId, @NotNull BigDecimal totalAmount, @NotBlank String currency) {}
    public record ChannelOrderResponse(UUID id, UUID channelId, UUID storeId, String externalOrderId, String status, BigDecimal totalAmount, String currency) {}
    public record CreateSyncJobRequest(@NotNull UUID channelId, @NotBlank String type) {}
    public record SyncJobResponse(UUID id, UUID channelId, String type, String status, Instant startedAt, Instant finishedAt, String message) {}
}
