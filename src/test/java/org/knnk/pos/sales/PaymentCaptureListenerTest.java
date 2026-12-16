package org.knnk.pos.sales;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.knnk.pos.common.events.OutboxEvent;
import org.knnk.pos.payments.gateway.GatewayResult;
import org.knnk.pos.payments.gateway.PaymentGateway;
import org.knnk.pos.payments.gateway.PaymentGatewayRegistry;
import org.knnk.pos.sales.domain.Payment;
import org.knnk.pos.sales.events.SaleEvents.PaymentCaptureRequestedEvent;
import org.knnk.pos.sales.repo.PaymentRepository;
import org.knnk.pos.sales.service.PaymentCaptureListener;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class PaymentCaptureListenerTest {

    @Mock PaymentRepository paymentRepository;
    @Mock PaymentGatewayRegistry gatewayRegistry;
    @Mock PaymentGateway paymentGateway;

    ObjectMapper mapper = new ObjectMapper();
    PaymentCaptureListener listener;

    UUID paymentId = UUID.randomUUID();
    Payment payment;

    @BeforeEach
    void setUp() {
        listener = new PaymentCaptureListener(mapper, paymentRepository, gatewayRegistry);
        payment = new Payment();
        payment.setId(paymentId);
        payment.setMethod("CARD");
        payment.setStatus("PENDING_CAPTURE");
    }

    private OutboxEvent event() {
        return new OutboxEvent("PaymentCaptureRequested", mapper.writeValueAsString(
                new PaymentCaptureRequestedEvent(paymentId, UUID.randomUUID(), new BigDecimal("10.00"), "USD", "CARD", null, "sale:0")));
    }

    @Test
    void capturesPendingPayment() {
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));
        when(gatewayRegistry.forMethod("CARD")).thenReturn(paymentGateway);
        when(paymentGateway.capture(any())).thenReturn(new GatewayResult("MOCK-9", GatewayResult.Status.CAPTURED, "ok"));

        listener.onDomainEvent(event());

        assertEquals("CAPTURED", payment.getStatus());
        assertEquals("MOCK-9", payment.getProviderReference());
        verify(paymentRepository).save(payment);
    }

    @Test
    void skipsAlreadyCapturedPayment() {
        payment.setStatus("CAPTURED");
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));

        listener.onDomainEvent(event());

        verify(gatewayRegistry, never()).forMethod(any());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void rethrowsWhenGatewayStillUnavailable() {
        when(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment));
        when(gatewayRegistry.forMethod("CARD")).thenReturn(paymentGateway);
        when(paymentGateway.capture(any())).thenReturn(new GatewayResult(null, GatewayResult.Status.UNAVAILABLE, "offline"));

        assertThrows(IllegalStateException.class, () -> listener.onDomainEvent(event()));
        assertEquals("PENDING_CAPTURE", payment.getStatus());
    }

    @Test
    void ignoresOtherEventTypes() {
        listener.onDomainEvent(new OutboxEvent("SaleCompleted", "{}"));
        verify(paymentRepository, never()).findById(any());
    }
}
