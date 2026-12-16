package org.knnk.pos.sales;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.knnk.pos.common.audit.AuditService;
import org.knnk.pos.common.context.StoreAccessGuard;
import org.knnk.pos.common.events.DomainEventPublisher;
import org.knnk.pos.common.idempotency.IdempotencyRecordRepository;
import org.knnk.pos.common.observability.PosMetrics;
import org.knnk.pos.common.web.BusinessRuleException;
import org.knnk.pos.inventory.domain.StockLevel;
import org.knnk.pos.inventory.repo.StockLevelRepository;
import org.knnk.pos.payments.gateway.GatewayResult;
import org.knnk.pos.payments.gateway.PaymentGateway;
import org.knnk.pos.payments.gateway.PaymentGatewayRegistry;
import org.knnk.pos.inventory.repo.StockMovementRepository;
import org.knnk.pos.sales.domain.Sale;
import org.knnk.pos.sales.domain.SaleLine;
import org.knnk.pos.sales.domain.SaleReturn;
import org.knnk.pos.catalog.domain.Variant;
import org.knnk.pos.tax.domain.TaxRate;
import org.knnk.pos.sales.dto.SalesDtos.AddLineRequest;
import org.knnk.pos.sales.dto.SalesDtos.CompleteSaleRequest;
import org.knnk.pos.sales.dto.SalesDtos.PaymentRequest;
import org.knnk.pos.sales.dto.SalesDtos.ReturnRequest;
import org.knnk.pos.sales.repo.PaymentRepository;
import org.knnk.pos.sales.repo.SaleLineRepository;
import org.knnk.pos.sales.repo.SaleRepository;
import org.knnk.pos.catalog.repo.VariantRepository;
import org.knnk.pos.sales.repo.SaleReturnLineRepository;
import org.knnk.pos.tax.repo.TaxRateRepository;
import org.knnk.pos.sales.repo.SaleReturnRepository;
import org.knnk.pos.sales.service.SalesService;
import org.knnk.pos.store.domain.Shift;
import org.knnk.pos.store.repo.ShiftRepository;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SalesServiceTest {

    @Mock SaleRepository saleRepo;
    @Mock SaleLineRepository lineRepo;
    @Mock PaymentRepository paymentRepo;
    @Mock SaleReturnRepository returnRepo;
    @Mock SaleReturnLineRepository returnLineRepo;
    @Mock StockLevelRepository stockRepo;
    @Mock StockMovementRepository movementRepo;
    @Mock DomainEventPublisher eventPublisher;
    @Mock AuditService auditService;
    @Mock StoreAccessGuard storeGuard;
    @Mock IdempotencyRecordRepository idempotencyRepo;
    @Mock ShiftRepository shiftRepo;
    @Mock VariantRepository variantRepo;
    @Mock TaxRateRepository taxRateRepo;
    @Mock PaymentGatewayRegistry gatewayRegistry;
    @Mock PaymentGateway paymentGateway;
    @Mock PosMetrics metrics;

    @InjectMocks SalesService service;

    UUID saleId;
    UUID storeId;
    UUID variantId;
    Sale sale;

    @BeforeEach
    void setUp() {
        saleId = UUID.randomUUID();
        storeId = UUID.randomUUID();
        variantId = UUID.randomUUID();
        sale = new Sale();
        sale.setId(saleId);
        sale.setStoreId(storeId);
        sale.setStatus("OPEN");
        sale.setCurrency("USD");
        sale.setTotalAmount(BigDecimal.ZERO);
    }

    private SaleLine line(long qty, String price) {
        SaleLine line = new SaleLine();
        line.setSaleId(saleId);
        line.setVariantId(variantId);
        line.setQuantity(qty);
        line.setUnitPrice(new BigDecimal(price));
        line.setLineTotal(new BigDecimal(price).multiply(BigDecimal.valueOf(qty)));
        return line;
    }

    private StockLevel level(long onHand) {
        StockLevel level = new StockLevel();
        level.setStoreId(storeId);
        level.setVariantId(variantId);
        level.setOnHand(onHand);
        return level;
    }

    @Test
    void completeRejectsPaymentMismatch() {
        when(saleRepo.findById(saleId)).thenReturn(Optional.of(sale));
        when(lineRepo.findBySaleId(saleId)).thenReturn(List.of(line(2, "10.00")));

        assertThrows(BusinessRuleException.class, () -> service.completeSale(saleId,
                new CompleteSaleRequest(List.of(new PaymentRequest("CASH", new BigDecimal("10.00"), "USD", null))), null));

        verify(stockRepo, never()).findByStoreIdAndVariantIdForUpdate(any(), any());
        verify(eventPublisher, never()).publish(any(), any(), any(), any());
    }

    @Test
    void completeRejectsInsufficientStock() {
        when(saleRepo.findById(saleId)).thenReturn(Optional.of(sale));
        when(lineRepo.findBySaleId(saleId)).thenReturn(List.of(line(2, "10.00")));
        when(stockRepo.findByStoreIdAndVariantIdForUpdate(storeId, variantId)).thenReturn(Optional.of(level(1)));

        assertThrows(BusinessRuleException.class, () -> service.completeSale(saleId,
                new CompleteSaleRequest(List.of(new PaymentRequest("CASH", new BigDecimal("20.00"), "USD", null))), null));

        verify(movementRepo, never()).save(any());
    }

    @Test
    void completeRejectsClosedShift() {
        sale.setShiftId(UUID.randomUUID());
        Shift shift = new Shift();
        shift.setId(sale.getShiftId());
        shift.setStoreId(storeId);
        shift.setStatus("CLOSED");
        when(saleRepo.findById(saleId)).thenReturn(Optional.of(sale));
        when(shiftRepo.findById(sale.getShiftId())).thenReturn(Optional.of(shift));

        assertThrows(BusinessRuleException.class, () -> service.completeSale(saleId, new CompleteSaleRequest(List.of()), null));

        verify(stockRepo, never()).findByStoreIdAndVariantIdForUpdate(any(), any());
    }

    @Test
    void addLineSnapshotsTaxAndCost() {
        UUID taxId = UUID.randomUUID();
        when(saleRepo.findById(saleId)).thenReturn(Optional.of(sale));
        Variant variant = new Variant();
        variant.setId(variantId);
        variant.setUnitCost(new BigDecimal("4.00"));
        variant.setTaxRateId(taxId);
        when(variantRepo.findById(variantId)).thenReturn(Optional.of(variant));
        TaxRate rate = new TaxRate();
        rate.setRate(new BigDecimal("0.2000"));
        when(taxRateRepo.findById(taxId)).thenReturn(Optional.of(rate));
        when(lineRepo.findBySaleId(saleId)).thenReturn(List.of());
        when(saleRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.addLine(saleId, new AddLineRequest(variantId, 1, new BigDecimal("12.00")));

        ArgumentCaptor<SaleLine> captor = ArgumentCaptor.forClass(SaleLine.class);
        verify(lineRepo).save(captor.capture());
        assertEquals(new BigDecimal("2.0000"), captor.getValue().getTaxAmount());
        assertEquals(new BigDecimal("4.00"), captor.getValue().getUnitCost());
    }

    @Test
    void cardPaymentIsCapturedThroughGateway() {
        when(saleRepo.findById(saleId)).thenReturn(Optional.of(sale));
        when(lineRepo.findBySaleId(saleId)).thenReturn(List.of(line(2, "10.00")));
        StockLevel stock = level(5);
        when(stockRepo.findByStoreIdAndVariantIdForUpdate(storeId, variantId)).thenReturn(Optional.of(stock));
        when(stockRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(saleRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(paymentRepo.findBySaleId(saleId)).thenReturn(List.of());
        when(gatewayRegistry.forMethod("CARD")).thenReturn(paymentGateway);
        when(paymentGateway.capture(any())).thenReturn(new GatewayResult("MOCK-1", GatewayResult.Status.CAPTURED, "ok"));

        service.completeSale(saleId,
                new CompleteSaleRequest(List.of(new PaymentRequest("CARD", new BigDecimal("20.00"), "USD", null))), null);

        verify(paymentGateway).capture(any());
        verify(eventPublisher, never()).publish(eq("Payment"), any(), eq("PaymentCaptureRequested"), any());
        assertEquals("COMPLETED", sale.getStatus());
    }

    @Test
    void cardPaymentQueuesCaptureWhenGatewayIsOffline() {
        when(saleRepo.findById(saleId)).thenReturn(Optional.of(sale));
        when(lineRepo.findBySaleId(saleId)).thenReturn(List.of(line(2, "10.00")));
        StockLevel stock = level(5);
        when(stockRepo.findByStoreIdAndVariantIdForUpdate(storeId, variantId)).thenReturn(Optional.of(stock));
        when(stockRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(saleRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(paymentRepo.findBySaleId(saleId)).thenReturn(List.of());
        when(gatewayRegistry.forMethod("CARD")).thenReturn(paymentGateway);
        when(paymentGateway.capture(any())).thenReturn(new GatewayResult(null, GatewayResult.Status.UNAVAILABLE, "offline"));

        service.completeSale(saleId,
                new CompleteSaleRequest(List.of(new PaymentRequest("CARD", new BigDecimal("20.00"), "USD", null))), null);

        // Sale still completes offline, capture is queued through the outbox
        assertEquals("COMPLETED", sale.getStatus());
        verify(eventPublisher).publish(eq("Payment"), any(), eq("PaymentCaptureRequested"), any());
    }

    @Test
    void declinedCardAbortsSale() {
        when(saleRepo.findById(saleId)).thenReturn(Optional.of(sale));
        when(lineRepo.findBySaleId(saleId)).thenReturn(List.of(line(2, "10.00")));
        StockLevel stock = level(5);
        when(stockRepo.findByStoreIdAndVariantIdForUpdate(storeId, variantId)).thenReturn(Optional.of(stock));
        when(stockRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(gatewayRegistry.forMethod("CARD")).thenReturn(paymentGateway);
        when(paymentGateway.capture(any())).thenReturn(new GatewayResult(null, GatewayResult.Status.DECLINED, "declined"));

        assertThrows(BusinessRuleException.class, () -> service.completeSale(saleId,
                new CompleteSaleRequest(List.of(new PaymentRequest("CARD", new BigDecimal("20.00"), "USD", null))), null));

        assertEquals("OPEN", sale.getStatus());
    }

    @Test
    void completeDeductsStockAndPublishesEvent() {
        when(saleRepo.findById(saleId)).thenReturn(Optional.of(sale));
        when(lineRepo.findBySaleId(saleId)).thenReturn(List.of(line(2, "10.00")));
        StockLevel stock = level(5);
        when(stockRepo.findByStoreIdAndVariantIdForUpdate(storeId, variantId)).thenReturn(Optional.of(stock));
        when(stockRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(saleRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(paymentRepo.findBySaleId(saleId)).thenReturn(List.of());

        var response = service.completeSale(saleId,
                new CompleteSaleRequest(List.of(new PaymentRequest("CASH", new BigDecimal("20.00"), "USD", null))), null);

        assertEquals("COMPLETED", response.status());
        assertEquals(3, stock.getOnHand());
        verify(movementRepo).save(any());
        verify(eventPublisher).publish(eq("Sale"), eq(saleId), eq("SaleCompleted"), any());
    }

    @Test
    void returnRestocksAndPublishesEvent() {
        sale.setStatus("COMPLETED");
        sale.setTotalAmount(new BigDecimal("20.00"));
        SaleLine sold = line(2, "10.00");
        when(saleRepo.findById(saleId)).thenReturn(Optional.of(sale));
        when(lineRepo.findBySaleId(saleId)).thenReturn(List.of(sold));
        StockLevel stock = level(3);
        when(stockRepo.findByStoreIdAndVariantIdForUpdate(storeId, variantId)).thenReturn(Optional.of(stock));
        when(stockRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(returnRepo.save(any())).thenAnswer(inv -> {
            SaleReturn ret = inv.getArgument(0);
            ret.setId(UUID.randomUUID());
            return ret;
        });
        when(saleRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = service.returnSale(saleId, new ReturnRequest(new BigDecimal("20.00"), "damaged", List.of(), null, null), null);

        assertEquals(5, stock.getOnHand());
        assertEquals("RETURNED", sale.getStatus());
        verify(eventPublisher).publish(eq("Sale"), eq(saleId), eq("SaleReturned"), any());
        assertEquals(new BigDecimal("20.00"), response.amount());
    }
}
