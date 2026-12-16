package org.knnk.pos.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class SalesDtos {
    public record CreateSaleRequest(@NotNull UUID storeId, UUID registerId, UUID employeeId, UUID customerId, UUID shiftId, @NotBlank String currency) {}
    public record AddLineRequest(@NotNull UUID variantId, @Positive long quantity, @NotNull BigDecimal unitPrice) {}
    public record PaymentRequest(@NotBlank String method, @NotNull BigDecimal amount, @NotBlank String currency, String reference) {}
    public record CompleteSaleRequest(List<PaymentRequest> payments) {}
    public record ReturnLine(@NotNull UUID variantId, @Positive long quantity) {}
    public record ReturnRequest(@NotNull BigDecimal amount, @NotBlank String reason, List<ReturnLine> lines, String refundMethod, UUID shiftId) {}
    public record SaleLineResponse(UUID id, UUID variantId, long quantity, BigDecimal unitPrice, BigDecimal lineTotal, BigDecimal taxAmount) {}
    public record PaymentResponse(UUID id, String method, BigDecimal amount, String currency, String reference, String status, String providerReference) {}
    public record SaleResponse(UUID id, UUID storeId, UUID registerId, UUID employeeId, UUID customerId, String status, BigDecimal totalAmount, String currency, List<SaleLineResponse> lines, List<PaymentResponse> payments) {}
    public record ReturnResponse(UUID id, UUID saleId, BigDecimal amount, BigDecimal taxAmount, String reason) {}
}
