package org.knnk.pos.payments.gateway;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * A capture request. {@code idempotencyKey} is stable across retries so a
 * redelivered capture can never charge the customer twice.
 */
public record GatewayRequest(UUID paymentId, UUID saleId, BigDecimal amount, String currency,
                             String method, String idempotencyKey, String reference) {
}
