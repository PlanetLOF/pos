package org.knnk.pos.sales.events;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** Published through the outbox; consumed by accounting, loyalty and other modules. */
public final class SaleEvents {

    private SaleEvents() {
    }

    public record Line(UUID variantId, long quantity, BigDecimal unitPrice, BigDecimal lineTotal, BigDecimal taxAmount,
                       BigDecimal unitCost) {
    }

    public record SaleCompletedEvent(UUID saleId, UUID storeId, UUID customerId, String currency,
                                     BigDecimal total, List<Line> lines) {
    }

    public record SaleReturnedEvent(UUID saleId, UUID storeId, UUID customerId, String currency,
                                    BigDecimal amount, BigDecimal taxAmount, BigDecimal costAmount) {
    }

    public record PaymentCaptureRequestedEvent(UUID paymentId, UUID saleId, BigDecimal amount, String currency,
                                               String method, String reference, String gatewayKey) {
    }
}
