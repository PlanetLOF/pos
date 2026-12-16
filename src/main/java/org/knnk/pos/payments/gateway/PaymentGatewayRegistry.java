package org.knnk.pos.payments.gateway;

import java.util.List;
import org.knnk.pos.common.web.BusinessRuleException;
import org.springframework.stereotype.Component;

@Component
public class PaymentGatewayRegistry {

    private final List<PaymentGateway> gateways;

    public PaymentGatewayRegistry(List<PaymentGateway> gateways) {
        this.gateways = gateways;
    }

    public PaymentGateway forMethod(String method) {
        return gateways.stream()
                .filter(gateway -> gateway.supports(method))
                .findFirst()
                .orElseThrow(() -> new BusinessRuleException("No payment gateway supports method " + method));
    }
}
