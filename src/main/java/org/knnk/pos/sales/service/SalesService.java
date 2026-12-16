package org.knnk.pos.sales.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import org.knnk.pos.common.audit.AuditService;
import org.knnk.pos.common.context.StoreAccessGuard;
import org.knnk.pos.common.events.DomainEventPublisher;
import org.knnk.pos.common.idempotency.IdempotencyRecord;
import org.knnk.pos.common.observability.PosMetrics;
import org.knnk.pos.common.idempotency.IdempotencyRecordRepository;
import org.knnk.pos.common.web.BusinessRuleException;
import org.knnk.pos.common.web.NotFoundException;
import org.knnk.pos.catalog.domain.Variant;
import org.knnk.pos.catalog.repo.VariantRepository;
import org.knnk.pos.tax.domain.TaxRate;
import org.knnk.pos.tax.repo.TaxRateRepository;
import org.knnk.pos.inventory.domain.StockLevel;
import org.knnk.pos.inventory.domain.StockMovement;
import org.knnk.pos.inventory.repo.StockLevelRepository;
import org.knnk.pos.inventory.repo.StockMovementRepository;
import org.knnk.pos.payments.gateway.GatewayRequest;
import org.knnk.pos.payments.gateway.GatewayResult;
import org.knnk.pos.payments.gateway.PaymentGateway;
import org.knnk.pos.payments.gateway.PaymentGatewayRegistry;
import org.knnk.pos.sales.domain.Payment;
import org.knnk.pos.sales.domain.Sale;
import org.knnk.pos.sales.domain.SaleLine;
import org.knnk.pos.sales.domain.SaleReturn;
import org.knnk.pos.sales.domain.SaleReturnLine;
import org.knnk.pos.sales.dto.SalesDtos.AddLineRequest;
import org.knnk.pos.sales.dto.SalesDtos.CompleteSaleRequest;
import org.knnk.pos.sales.dto.SalesDtos.CreateSaleRequest;
import org.knnk.pos.sales.dto.SalesDtos.PaymentRequest;
import org.knnk.pos.sales.dto.SalesDtos.PaymentResponse;
import org.knnk.pos.sales.dto.SalesDtos.ReturnLine;
import org.knnk.pos.sales.dto.SalesDtos.ReturnRequest;
import org.knnk.pos.sales.dto.SalesDtos.ReturnResponse;
import org.knnk.pos.sales.dto.SalesDtos.SaleLineResponse;
import org.knnk.pos.sales.dto.SalesDtos.SaleResponse;
import org.knnk.pos.sales.events.SaleEvents;
import org.knnk.pos.sales.repo.PaymentRepository;
import org.knnk.pos.sales.repo.SaleLineRepository;
import org.knnk.pos.sales.repo.SaleRepository;
import org.knnk.pos.sales.repo.SaleReturnLineRepository;
import org.knnk.pos.sales.repo.SaleReturnRepository;
import org.knnk.pos.store.domain.Shift;
import org.knnk.pos.store.repo.ShiftRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SalesService {

    static final String CREATE_SALE = "CREATE_SALE";
    static final String COMPLETE_SALE = "COMPLETE_SALE";
    static final String RETURN_SALE = "RETURN_SALE";

    private final SaleRepository saleRepo;
    private final SaleLineRepository lineRepo;
    private final PaymentRepository paymentRepo;
    private final SaleReturnRepository returnRepo;
    private final SaleReturnLineRepository returnLineRepo;
    private final StockLevelRepository stockRepo;
    private final StockMovementRepository movementRepo;
    private final DomainEventPublisher eventPublisher;
    private final AuditService auditService;
    private final StoreAccessGuard storeGuard;
    private final IdempotencyRecordRepository idempotencyRepo;
    private final ShiftRepository shiftRepo;
    private final VariantRepository variantRepo;
    private final TaxRateRepository taxRateRepo;
    private final PaymentGatewayRegistry gatewayRegistry;
    private final PosMetrics metrics;

    public SalesService(SaleRepository saleRepo, SaleLineRepository lineRepo, PaymentRepository paymentRepo,
            SaleReturnRepository returnRepo, SaleReturnLineRepository returnLineRepo, StockLevelRepository stockRepo, StockMovementRepository movementRepo,
            DomainEventPublisher eventPublisher, AuditService auditService, StoreAccessGuard storeGuard,
            IdempotencyRecordRepository idempotencyRepo, ShiftRepository shiftRepo,
            VariantRepository variantRepo, TaxRateRepository taxRateRepo,
            PaymentGatewayRegistry gatewayRegistry, PosMetrics metrics) {
        this.saleRepo = saleRepo;
        this.lineRepo = lineRepo;
        this.paymentRepo = paymentRepo;
        this.returnRepo = returnRepo;
        this.returnLineRepo = returnLineRepo;
        this.stockRepo = stockRepo;
        this.movementRepo = movementRepo;
        this.eventPublisher = eventPublisher;
        this.auditService = auditService;
        this.storeGuard = storeGuard;
        this.idempotencyRepo = idempotencyRepo;
        this.shiftRepo = shiftRepo;
        this.variantRepo = variantRepo;
        this.taxRateRepo = taxRateRepo;
        this.gatewayRegistry = gatewayRegistry;
        this.metrics = metrics;
    }

    public SaleResponse createSale(CreateSaleRequest req, String idempotencyKey) {
        storeGuard.check(req.storeId());
        if (idempotencyKey != null) {
            var existing = idempotencyRepo.findByKeyAndOperation(idempotencyKey, CREATE_SALE);
            if (existing.isPresent()) {
                return getSale(existing.get().getResourceId());
            }
        }
        Shift shift = null;
        if (req.shiftId() != null) {
            shift = shiftRepo.findById(req.shiftId())
                    .orElseThrow(() -> new NotFoundException("Shift not found: " + req.shiftId()));
            if (!shift.getStoreId().equals(req.storeId())) {
                throw new BusinessRuleException("Shift " + req.shiftId() + " does not belong to store " + req.storeId());
            }
            if (!"OPEN".equals(shift.getStatus())) {
                throw new BusinessRuleException("Shift " + req.shiftId() + " is not open");
            }
        }
        Sale sale = new Sale();
        sale.setStoreId(req.storeId());
        sale.setRegisterId(req.registerId());
        sale.setEmployeeId(req.employeeId());
        sale.setCustomerId(req.customerId());
        sale.setShiftId(shift == null ? null : shift.getId());
        sale.setStatus("OPEN");
        sale.setCurrency(req.currency());
        sale.setTotalAmount(BigDecimal.ZERO);
        sale = saleRepo.save(sale);
        if (idempotencyKey != null) {
            saveIdempotencyKey(idempotencyKey, CREATE_SALE, sale.getId());
        }
        return toResponse(sale);
    }

    public SaleResponse addLine(UUID saleId, AddLineRequest req) {
        Sale sale = findSale(saleId);
        if (!"OPEN".equals(sale.getStatus())) {
            throw new BusinessRuleException("Sale " + saleId + " is not open");
        }
        Variant variant = variantRepo.findById(req.variantId())
                .orElseThrow(() -> new NotFoundException("Variant not found: " + req.variantId()));
        SaleLine line = new SaleLine();
        line.setSaleId(saleId);
        line.setVariantId(req.variantId());
        line.setQuantity(req.quantity());
        line.setUnitPrice(req.unitPrice());
        line.setLineTotal(req.unitPrice().multiply(BigDecimal.valueOf(req.quantity())));
        line.setTaxAmount(taxFor(variant, line.getLineTotal()));
        line.setUnitCost(variant.getUnitCost() == null ? BigDecimal.ZERO : variant.getUnitCost());
        lineRepo.save(line);
        recalculateTotal(sale);
        return toResponse(sale);
    }

    public SaleResponse completeSale(UUID saleId, CompleteSaleRequest req, String idempotencyKey) {
        if (idempotencyKey != null) {
            var existing = idempotencyRepo.findByKeyAndOperation(idempotencyKey, COMPLETE_SALE);
            if (existing.isPresent()) {
                return getSale(existing.get().getResourceId());
            }
        }
        Sale sale = findSale(saleId);
        if (!"OPEN".equals(sale.getStatus())) {
            throw new BusinessRuleException("Sale " + saleId + " is not open");
        }
        if (sale.getShiftId() != null) {
            Shift shift = shiftRepo.findById(sale.getShiftId())
                    .orElseThrow(() -> new NotFoundException("Shift not found: " + sale.getShiftId()));
            if (!"OPEN".equals(shift.getStatus())) {
                throw new BusinessRuleException("Shift " + shift.getId() + " is not open");
            }
        }

        List<SaleLine> lines = lineRepo.findBySaleId(saleId);
        if (lines.isEmpty()) {
            throw new BusinessRuleException("Cannot complete a sale without lines");
        }
        BigDecimal total = lines.stream().map(SaleLine::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        sale.setTotalAmount(total);

        List<PaymentRequest> payments = req.payments() == null ? List.of() : req.payments();
        BigDecimal paid = payments.stream().map(PaymentRequest::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (paid.compareTo(total) != 0) {
            throw new BusinessRuleException("Payments (" + paid + ") do not match sale total (" + total + ")");
        }
        for (PaymentRequest payment : payments) {
            if (!sale.getCurrency().equals(payment.currency())) {
                throw new BusinessRuleException("Payment currency " + payment.currency() + " does not match sale currency " + sale.getCurrency());
            }
        }

        for (SaleLine line : lines) {
            deductStock(sale, line);
        }
        int paymentIndex = 0;
        for (PaymentRequest paymentRequest : payments) {
            capturePayment(sale, paymentRequest, paymentIndex++);
        }

        sale.setStatus("COMPLETED");
        saleRepo.save(sale);
        metrics.saleCompleted();

        eventPublisher.publish("Sale", sale.getId(), "SaleCompleted", new SaleEvents.SaleCompletedEvent(
                sale.getId(), sale.getStoreId(), sale.getCustomerId(), sale.getCurrency(), total,
                lines.stream().map(l -> new SaleEvents.Line(l.getVariantId(), l.getQuantity(), l.getUnitPrice(), l.getLineTotal(), l.getTaxAmount(), l.getUnitCost())).toList()));
        auditService.record("SALE_COMPLETED", "Sale", sale.getId(), "total=" + total + " currency=" + sale.getCurrency());

        if (idempotencyKey != null) {
            saveIdempotencyKey(idempotencyKey, COMPLETE_SALE, sale.getId());
        }
        return toResponse(sale);
    }

    public SaleResponse voidSale(UUID saleId) {
        Sale sale = findSale(saleId);
        if (!"OPEN".equals(sale.getStatus())) {
            throw new BusinessRuleException("Only open sales can be voided; use returns for completed sales");
        }
        sale.setStatus("VOIDED");
        saleRepo.save(sale);
        auditService.record("SALE_VOIDED", "Sale", sale.getId(), "saleId=" + saleId);
        return toResponse(sale);
    }

    public ReturnResponse returnSale(UUID saleId, ReturnRequest req, String idempotencyKey) {
        if (idempotencyKey != null) {
            var existing = idempotencyRepo.findByKeyAndOperation(idempotencyKey, RETURN_SALE);
            if (existing.isPresent()) {
                SaleReturn prior = returnRepo.findById(existing.get().getResourceId())
                        .orElseThrow(() -> new NotFoundException("Sale return not found: " + existing.get().getResourceId()));
                findSale(prior.getSaleId());
                return toReturnResponse(prior);
            }
        }
        Sale sale = findSale(saleId);
        if (!List.of("COMPLETED", "PARTIALLY_RETURNED").contains(sale.getStatus())) {
            throw new BusinessRuleException("Sale " + saleId + " is not returnable");
        }
        BigDecimal alreadyReturned = returnRepo.findBySaleId(saleId).stream()
                .map(SaleReturn::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalAfter = alreadyReturned.add(req.amount());
        if (totalAfter.compareTo(sale.getTotalAmount()) > 0) {
            throw new BusinessRuleException("Return amount " + req.amount() + " exceeds remaining returnable amount "
                    + sale.getTotalAmount().subtract(alreadyReturned));
        }

        List<SaleLine> saleLines = lineRepo.findBySaleId(saleId);
        List<ReturnLine> returnLines = new java.util.ArrayList<>();
        if (req.lines() == null || req.lines().isEmpty()) {
            for (SaleLine sold : saleLines) {
                long remaining = sold.getQuantity() - returnLineRepo.returnedQuantity(sold.getVariantId(), saleId);
                if (remaining > 0) {
                    returnLines.add(new ReturnLine(sold.getVariantId(), remaining));
                }
            }
        } else {
            for (ReturnLine requested : req.lines()) {
                SaleLine soldLine = saleLines.stream()
                        .filter(l -> l.getVariantId().equals(requested.variantId()))
                        .findFirst()
                        .orElseThrow(() -> new BusinessRuleException("Variant " + requested.variantId() + " was not part of sale " + saleId));
                long remaining = soldLine.getQuantity() - returnLineRepo.returnedQuantity(requested.variantId(), saleId);
                if (requested.quantity() > remaining) {
                    throw new BusinessRuleException("Cannot return " + requested.quantity() + " of variant "
                            + requested.variantId() + "; only " + remaining + " remain returnable");
                }
                returnLines.add(requested);
            }
        }

        if (req.shiftId() != null) {
            Shift shift = shiftRepo.findById(req.shiftId())
                    .orElseThrow(() -> new NotFoundException("Shift not found: " + req.shiftId()));
            if (!shift.getStoreId().equals(sale.getStoreId())) {
                throw new BusinessRuleException("Shift " + req.shiftId() + " does not belong to store " + sale.getStoreId());
            }
            if (!"OPEN".equals(shift.getStatus())) {
                throw new BusinessRuleException("Shift " + req.shiftId() + " is not open");
            }
        }

        BigDecimal returnTax = BigDecimal.ZERO;
        BigDecimal returnCost = BigDecimal.ZERO;
        for (ReturnLine requested : returnLines) {
            SaleLine soldLine = saleLines.stream()
                    .filter(l -> l.getVariantId().equals(requested.variantId()))
                    .findFirst()
                    .orElseThrow(() -> new BusinessRuleException("Variant " + requested.variantId() + " was not part of sale " + saleId));
            if (soldLine.getQuantity() > 0) {
                BigDecimal taxPerUnit = soldLine.getTaxAmount()
                        .divide(BigDecimal.valueOf(soldLine.getQuantity()), 4, RoundingMode.HALF_UP);
                returnTax = returnTax.add(taxPerUnit.multiply(BigDecimal.valueOf(requested.quantity())));
                returnCost = returnCost.add(soldLine.getUnitCost().multiply(BigDecimal.valueOf(requested.quantity())));
            }
        }

        SaleReturn saleReturn = new SaleReturn();
        saleReturn.setSaleId(saleId);
        saleReturn.setAmount(req.amount());
        saleReturn.setTaxAmount(returnTax);
        saleReturn.setReason(req.reason());
        saleReturn.setShiftId(req.shiftId());
        saleReturn.setRefundMethod(req.refundMethod() == null ? "CASH" : req.refundMethod());
        saleReturn = returnRepo.save(saleReturn);

        for (ReturnLine returnLine : returnLines) {
            restock(sale, returnLine);
            SaleReturnLine recorded = new SaleReturnLine();
            recorded.setSaleReturnId(saleReturn.getId());
            recorded.setVariantId(returnLine.variantId());
            recorded.setQuantity(returnLine.quantity());
            returnLineRepo.save(recorded);
        }

        sale.setStatus(totalAfter.compareTo(sale.getTotalAmount()) >= 0 ? "RETURNED" : "PARTIALLY_RETURNED");
        saleRepo.save(sale);
        metrics.saleReturned();

        eventPublisher.publish("Sale", saleId, "SaleReturned", new SaleEvents.SaleReturnedEvent(
                saleId, sale.getStoreId(), sale.getCustomerId(), sale.getCurrency(), req.amount(), returnTax, returnCost));
        auditService.record("SALE_RETURNED", "Sale", saleId, "amount=" + req.amount() + " reason=" + req.reason());

        if (idempotencyKey != null) {
            saveIdempotencyKey(idempotencyKey, RETURN_SALE, saleReturn.getId());
        }
        return toReturnResponse(saleReturn);
    }

    private ReturnResponse toReturnResponse(SaleReturn saleReturn) {
        return new ReturnResponse(saleReturn.getId(), saleReturn.getSaleId(), saleReturn.getAmount(), saleReturn.getTaxAmount(), saleReturn.getReason());
    }

    @Transactional(readOnly = true)
    public SaleResponse getSale(UUID id) {
        Sale sale = saleRepo.findById(id).orElseThrow(() -> new NotFoundException("Sale not found: " + id));
        storeGuard.check(sale.getStoreId());
        return toResponse(sale);
    }

    @Transactional(readOnly = true)
    public org.knnk.pos.common.web.PageResponse<SaleResponse> listSales(UUID storeId, org.springframework.data.domain.Pageable pageable) {
        storeGuard.check(storeId);
        return org.knnk.pos.common.web.PageResponse.of(saleRepo.findByStoreId(storeId, pageable), this::toResponse);
    }

    private Sale findSale(UUID saleId) {
        Sale sale = saleRepo.findById(saleId).orElseThrow(() -> new NotFoundException("Sale not found: " + saleId));
        storeGuard.check(sale.getStoreId());
        return sale;
    }

    /**
     * Cash is captured locally. Other tenders go through the gateway with a
     * deterministic idempotency key: an unreachable gateway leaves the payment
     * PENDING_CAPTURE and queues an outbox retry, so the sale still completes
     * offline and a redelivered capture can never charge twice.
     */
    private void capturePayment(Sale sale, PaymentRequest request, int paymentIndex) {
        Payment payment = new Payment();
        payment.setSaleId(sale.getId());
        payment.setMethod(request.method());
        payment.setAmount(request.amount());
        payment.setCurrency(request.currency());
        payment.setReference(request.reference());
        payment.setStatus("PENDING");
        paymentRepo.save(payment);

        if ("CASH".equalsIgnoreCase(request.method())) {
            payment.setStatus("CAPTURED");
            paymentRepo.save(payment);
            return;
        }

        String gatewayKey = sale.getId() + ":" + paymentIndex;
        payment.setGatewayKey(gatewayKey);
        PaymentGateway gateway = gatewayRegistry.forMethod(request.method());
        GatewayResult result = gateway.capture(new GatewayRequest(payment.getId(), sale.getId(),
                request.amount(), request.currency(), request.method(), gatewayKey, request.reference()));

        switch (result.status()) {
            case CAPTURED -> {
                payment.setStatus("CAPTURED");
                payment.setProviderReference(result.providerReference());
            }
            case UNAVAILABLE -> {
                metrics.captureQueued();
                payment.setStatus("PENDING_CAPTURE");
                eventPublisher.publish("Payment", payment.getId(), "PaymentCaptureRequested",
                        new SaleEvents.PaymentCaptureRequestedEvent(payment.getId(), sale.getId(),
                                request.amount(), request.currency(), request.method(), request.reference(), gatewayKey));
            }
            case DECLINED -> throw new BusinessRuleException("Payment declined: " + result.message());
        }
        paymentRepo.save(payment);
    }

    private void deductStock(Sale sale, SaleLine line) {
        StockLevel level = stockRepo.findByStoreIdAndVariantIdForUpdate(sale.getStoreId(), line.getVariantId())
                .orElseThrow(() -> new BusinessRuleException("No stock tracked for variant " + line.getVariantId() + " in store " + sale.getStoreId()));
        if (level.getOnHand() < line.getQuantity()) {
            throw new BusinessRuleException("Insufficient stock for variant " + line.getVariantId()
                    + ": on hand " + level.getOnHand() + ", requested " + line.getQuantity());
        }
        level.setOnHand(level.getOnHand() - line.getQuantity());
        stockRepo.save(level);
        recordMovement(sale, line.getVariantId(), -line.getQuantity(), "SALE");
    }

    private void restock(Sale sale, ReturnLine returnLine) {
        StockLevel level = stockRepo.findByStoreIdAndVariantIdForUpdate(sale.getStoreId(), returnLine.variantId())
                .orElseThrow(() -> new BusinessRuleException("No stock tracked for variant " + returnLine.variantId()));
        level.setOnHand(level.getOnHand() + returnLine.quantity());
        stockRepo.save(level);
        recordMovement(sale, returnLine.variantId(), returnLine.quantity(), "RETURN");
    }

    private void recordMovement(Sale sale, UUID variantId, long quantity, String reason) {
        StockMovement movement = new StockMovement();
        movement.setStoreId(sale.getStoreId());
        movement.setVariantId(variantId);
        movement.setQuantity(quantity);
        movement.setReason(reason);
        movement.setReferenceId(sale.getId());
        movementRepo.save(movement);
    }

    private void saveIdempotencyKey(String key, String operation, UUID resourceId) {
        IdempotencyRecord record = new IdempotencyRecord();
        record.setKey(key);
        record.setOperation(operation);
        record.setResourceId(resourceId);
        try {
            idempotencyRepo.saveAndFlush(record);
        } catch (DataIntegrityViolationException ex) {
            throw new org.knnk.pos.common.web.ConflictException("Idempotency key already used for " + operation);
        }
    }

    /** Prices are tax-inclusive shelf prices; the tax portion is backed out per line. */
    private BigDecimal taxFor(Variant variant, BigDecimal gross) {
        if (variant.getTaxRateId() == null) {
            return BigDecimal.ZERO;
        }
        TaxRate rate = taxRateRepo.findById(variant.getTaxRateId()).orElse(null);
        if (rate == null || rate.getRate() == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal net = gross.divide(BigDecimal.ONE.add(rate.getRate()), 4, RoundingMode.HALF_UP);
        return gross.subtract(net).max(BigDecimal.ZERO);
    }

    private void recalculateTotal(Sale sale) {
        BigDecimal total = lineRepo.findBySaleId(sale.getId()).stream()
                .map(SaleLine::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        sale.setTotalAmount(total);
        saleRepo.save(sale);
    }

    private SaleResponse toResponse(Sale s) {
        List<SaleLineResponse> lines = lineRepo.findBySaleId(s.getId()).stream()
                .map(l -> new SaleLineResponse(l.getId(), l.getVariantId(), l.getQuantity(), l.getUnitPrice(), l.getLineTotal(), l.getTaxAmount())).toList();
        List<PaymentResponse> payments = paymentRepo.findBySaleId(s.getId()).stream()
                .map(p -> new PaymentResponse(p.getId(), p.getMethod(), p.getAmount(), p.getCurrency(), p.getReference(), p.getStatus(), p.getProviderReference())).toList();
        return new SaleResponse(s.getId(), s.getStoreId(), s.getRegisterId(), s.getEmployeeId(), s.getCustomerId(),
                s.getStatus(), s.getTotalAmount(), s.getCurrency(), lines, payments);
    }
}
