package org.knnk.pos.payments;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.knnk.pos.payments.gateway.GatewayRequest;
import org.knnk.pos.payments.gateway.GatewayResult;
import org.knnk.pos.payments.gateway.MockPaymentGateway;

class MockPaymentGatewayTest {

    MockPaymentGateway gateway = new MockPaymentGateway();

    private GatewayRequest request(String key, String reference) {
        return new GatewayRequest(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("10.00"), "USD", "CARD", key, reference);
    }

    @Test
    void captureIsIdempotentPerKey() {
        GatewayResult first = gateway.capture(request("sale:0", null));
        GatewayResult second = gateway.capture(request("sale:0", null));
        assertEquals(GatewayResult.Status.CAPTURED, first.status());
        assertEquals(first.providerReference(), second.providerReference());
        assertNotNull(first.providerReference());
    }

    @Test
    void declineReferenceIsDeclined() {
        assertEquals(GatewayResult.Status.DECLINED, gateway.capture(request("k1", "DECLINE-1")).status());
    }

    @Test
    void offlineReferenceIsUnavailable() {
        assertEquals(GatewayResult.Status.UNAVAILABLE, gateway.capture(request("k2", "OFFLINE-1")).status());
    }

    @Test
    void cashIsNotSupported() {
        assertTrue(!gateway.supports("CASH"));
        assertTrue(gateway.supports("CARD"));
    }
}
