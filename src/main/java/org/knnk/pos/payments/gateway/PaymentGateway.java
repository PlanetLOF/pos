package org.knnk.pos.payments.gateway;

/** Port for external payment providers (card terminals, PSPs, gift-card systems). */
public interface PaymentGateway {

    String name();

    boolean supports(String method);

    GatewayResult capture(GatewayRequest request);
}
