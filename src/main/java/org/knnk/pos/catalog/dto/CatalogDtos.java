package org.knnk.pos.catalog.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;
public class CatalogDtos {
    public record CreateProductRequest(@NotBlank String sku, @NotBlank String name, String description) {}
    public record ProductResponse(UUID id, String sku, String name, String description, boolean active) {}
    public record CreateVariantRequest(@NotNull UUID productId, @NotBlank String name, @NotNull BigDecimal price, @NotBlank String currency, UUID taxRateId, BigDecimal unitCost) {}
    public record VariantResponse(UUID id, UUID productId, String name, BigDecimal price, String currency, UUID taxRateId, BigDecimal unitCost) {}
    public record CreateBarcodeRequest(@NotNull UUID variantId, @NotBlank String value) {}
    public record BarcodeResponse(UUID id, UUID variantId, String value) {}
    public record RegisterRfidTagRequest(@NotNull UUID variantId, @NotBlank String epc) {}
    public record RfidTagResponse(UUID id, UUID variantId, String epc, String status) {}
}
