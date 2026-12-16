package org.knnk.pos.inventory.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
public class InventoryDtos {
    public record StockLevelResponse(UUID id, UUID storeId, UUID variantId, long onHand, long reserved) {}
    public record AdjustStockRequest(@NotNull UUID storeId, @NotNull UUID variantId, long quantity, @NotBlank String reason) {}
    public record StockMovementResponse(UUID id, UUID storeId, UUID variantId, long quantity, String reason, UUID referenceId) {}
    public record CreatePurchaseOrderRequest(@NotNull UUID storeId, @NotBlank String supplierName, LocalDate expectedDate, List<Line> lines) {
        public record Line(@NotNull UUID variantId, long quantity, @NotNull BigDecimal unitCost) {}
    }
    public record PurchaseOrderResponse(UUID id, UUID storeId, String supplierName, String status, LocalDate expectedDate, List<Line> lines) {
        public record Line(UUID id, UUID variantId, long quantity, BigDecimal unitCost) {}
    }
    public record CreateTransferRequest(@NotNull UUID fromStoreId, @NotNull UUID toStoreId) {}
    public record TransferResponse(UUID id, UUID fromStoreId, UUID toStoreId, String status) {}
    public record CreateStocktakeRequest(@NotNull UUID storeId, String notes) {}
    public record StocktakeResponse(UUID id, UUID storeId, String status, String notes) {}
}
