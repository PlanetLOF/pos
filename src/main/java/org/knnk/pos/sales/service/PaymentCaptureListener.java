package org.knnk.pos.sales.service;

import org.knnk.pos.common.events.OutboxEvent;
import org.knnk.pos.payments.gateway.GatewayRequest;
import org.knnk.pos.payments.gateway.GatewayResult;
import org.knnk.pos.payments.gateway.PaymentGateway;
import org.knnk.pos.payments.gateway.PaymentGatewayRegistry;
import org.knnk.pos.sales.domain.Payment;
import org.knnk.pos.sales.events.SaleEvents.PaymentCaptureRequestedEvent;
import org.knnk.pos.sales.repo.PaymentRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * Retries captures queued while the gateway was unreachable. Idempotent: a
 * payment that is already captured is skipped, and the gateway call reuses the
 * original idempotency key. Failures are rethrown so the outbox redelivers.
 */
@Component
public class PaymentCaptureListener {

    private final ObjectMapper objectMapper;
    private final PaymentRepository paymentRepository;
    private final PaymentGatewayRegistry gatewayRegistry;

    public PaymentCaptureListener(ObjectMapper objectMapper, PaymentRepository paymentRepository,
            PaymentGatewayRegistry gatewayRegistry) {
        this.objectMapper = objectMapper;
        this.paymentRepository = paymentRepository;
        this.gatewayRegistry = gatewayRegistry;
    }

    @EventListener
    public void onDomainEvent(OutboxEvent event) {
        if (!"PaymentCaptureRequested".equals(event.eventType())) {
            return;
        }
        PaymentCaptureRequestedEvent payload = objectMapper.readValue(event.payload(), PaymentCaptureRequestedEvent.class);
        Payment payment = paymentRepository.findById(payload.paymentId())
                .orElseThrow(() -> new IllegalStateException("Payment not found: " + payload.paymentId()));
        if ("CAPTURED".equals(payment.getStatus())) {
            return;
        }
        PaymentGateway gateway = gatewayRegistry.forMethod(payment.getMethod());
        GatewayResult result = gateway.capture(new GatewayRequest(payment.getId(), payload.saleId(),
                payload.amount(), payload.currency(), payment.getMethod(), payload.gatewayKey(), payload.reference()));
        if (result.status() != GatewayResult.Status.CAPTURED) {
            throw new IllegalStateException("Payment capture failed: " + result.message());
        }
        payment.setStatus("CAPTURED");
        payment.setProviderReference(result.providerReference());
        paymentRepository.save(payment);
    }
}
