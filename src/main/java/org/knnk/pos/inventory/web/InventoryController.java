package org.knnk.pos.inventory.web;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.knnk.pos.inventory.dto.InventoryDtos.*;
import org.knnk.pos.inventory.service.InventoryService;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {
    private final InventoryService service;
    public InventoryController(InventoryService service) { this.service = service; }

    @PostMapping("/adjustments") @ResponseStatus(HttpStatus.CREATED)
    public StockMovementResponse adjust(@Valid @RequestBody AdjustStockRequest req) { return service.adjust(req); }

    @GetMapping("/stores/{storeId}/stock") public List<StockLevelResponse> levels(@PathVariable UUID storeId) { return service.levelsForStore(storeId); }
    @GetMapping("/stores/{storeId}/movements") public org.knnk.pos.common.web.PageResponse<StockMovementResponse> movements(@PathVariable UUID storeId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) { return service.movementsForStore(storeId, org.knnk.pos.common.web.PageRequests.newestFirst(page, size)); }

    @PostMapping("/purchase-orders") @ResponseStatus(HttpStatus.CREATED)
    public PurchaseOrderResponse createPo(@Valid @RequestBody CreatePurchaseOrderRequest req) { return service.createPurchaseOrder(req); }
    @GetMapping("/purchase-orders/{id}") public PurchaseOrderResponse getPo(@PathVariable UUID id) { return service.getPurchaseOrder(id); }
    @GetMapping("/stores/{storeId}/purchase-orders") public List<PurchaseOrderResponse> listPos(@PathVariable UUID storeId) { return service.listPurchaseOrders(storeId); }

    @PostMapping("/transfers") @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse createTransfer(@Valid @RequestBody CreateTransferRequest req) { return service.createTransfer(req); }
    @GetMapping("/transfers/{id}") public TransferResponse getTransfer(@PathVariable UUID id) { return service.getTransfer(id); }

    @PostMapping("/stocktakes") @ResponseStatus(HttpStatus.CREATED)
    public StocktakeResponse createStocktake(@Valid @RequestBody CreateStocktakeRequest req) { return service.createStocktake(req); }
    @GetMapping("/stores/{storeId}/stocktakes") public List<StocktakeResponse> listStocktakes(@PathVariable UUID storeId) { return service.listStocktakes(storeId); }
}
