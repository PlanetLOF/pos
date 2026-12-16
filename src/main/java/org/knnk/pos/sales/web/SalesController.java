package org.knnk.pos.sales.web;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.knnk.pos.sales.dto.SalesDtos.AddLineRequest;
import org.knnk.pos.sales.dto.SalesDtos.CompleteSaleRequest;
import org.knnk.pos.sales.dto.SalesDtos.CreateSaleRequest;
import org.knnk.pos.sales.dto.SalesDtos.ReturnRequest;
import org.knnk.pos.sales.dto.SalesDtos.ReturnResponse;
import org.knnk.pos.sales.dto.SalesDtos.SaleResponse;
import org.knnk.pos.sales.service.SalesService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/sales")
public class SalesController {

    private final SalesService service;

    public SalesController(SalesService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResponse create(@Valid @RequestBody CreateSaleRequest req,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return service.createSale(req, idempotencyKey);
    }

    @PostMapping("/{saleId}/lines")
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResponse addLine(@PathVariable UUID saleId, @Valid @RequestBody AddLineRequest req) {
        return service.addLine(saleId, req);
    }

    @PostMapping("/{saleId}/complete")
    public SaleResponse complete(@PathVariable UUID saleId,
            @RequestBody(required = false) CompleteSaleRequest req,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return service.completeSale(saleId, req == null ? new CompleteSaleRequest(List.of()) : req, idempotencyKey);
    }

    @PostMapping("/{saleId}/void")
    public SaleResponse voidSale(@PathVariable UUID saleId) {
        return service.voidSale(saleId);
    }

    @PostMapping("/{saleId}/returns")
    @ResponseStatus(HttpStatus.CREATED)
    public ReturnResponse returnSale(@PathVariable UUID saleId, @Valid @RequestBody ReturnRequest req,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return service.returnSale(saleId, req, idempotencyKey);
    }

    @GetMapping("/{id}")
    public SaleResponse get(@PathVariable UUID id) {
        return service.getSale(id);
    }

    @GetMapping("/store/{storeId}")
    public org.knnk.pos.common.web.PageResponse<SaleResponse> list(@PathVariable UUID storeId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.listSales(storeId, org.knnk.pos.common.web.PageRequests.newestFirst(page, size));
    }
}
