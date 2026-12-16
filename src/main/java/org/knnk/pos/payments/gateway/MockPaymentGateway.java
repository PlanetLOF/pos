package org.knnk.pos.payments.gateway;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Development gateway. Idempotent by key: a repeated capture returns the
 * original approval. References prefixed with DECLINE or OFFLINE simulate a
 * declined card and an unreachable provider.
 */
@Component
public class MockPaymentGateway implements PaymentGateway {

    private final Map<String, GatewayResult> captures = new ConcurrentHashMap<>();

    @Override
    public String name() {
        return "mock";
    }

    @Override
    public boolean supports(String method) {
        return method != null && !"CASH".equalsIgnoreCase(method);
    }

    @Override
    public GatewayResult capture(GatewayRequest request) {
        if (request.reference() != null && request.reference().startsWith("DECLINE")) {
            return new GatewayResult(null, GatewayResult.Status.DECLINED, "Mock card declined");
        }
        if (request.reference() != null && request.reference().startsWith("OFFLINE")) {
            return new GatewayResult(null, GatewayResult.Status.UNAVAILABLE, "Mock gateway unreachable");
        }
        return captures.computeIfAbsent(request.idempotencyKey(),
                key -> new GatewayResult("MOCK-" + UUID.randomUUID(), GatewayResult.Status.CAPTURED, "Approved"));
    }
}
