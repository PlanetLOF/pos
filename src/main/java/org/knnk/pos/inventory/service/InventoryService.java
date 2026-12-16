package org.knnk.pos.inventory.service;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.knnk.pos.common.context.StoreAccessGuard;
import org.knnk.pos.common.web.NotFoundException;
import org.knnk.pos.inventory.domain.*;
import org.knnk.pos.inventory.dto.InventoryDtos.*;
import org.knnk.pos.inventory.repo.*;

@Service
@Transactional
public class InventoryService {
    private final StockLevelRepository stockRepo; private final StockMovementRepository movementRepo;
    private final PurchaseOrderRepository poRepo; private final PurchaseOrderLineRepository polRepo;
    private final StockTransferRepository transferRepo; private final StocktakeRepository stocktakeRepo;
    private final StoreAccessGuard storeGuard;
    public InventoryService(StockLevelRepository stockRepo, StockMovementRepository movementRepo, PurchaseOrderRepository poRepo, PurchaseOrderLineRepository polRepo, StockTransferRepository transferRepo, StocktakeRepository stocktakeRepo, StoreAccessGuard storeGuard) {
        this.stockRepo = stockRepo; this.movementRepo = movementRepo; this.poRepo = poRepo; this.polRepo = polRepo; this.transferRepo = transferRepo; this.stocktakeRepo = stocktakeRepo; this.storeGuard = storeGuard;
    }

    public StockMovementResponse adjust(AdjustStockRequest req) {
        storeGuard.check(req.storeId());
        StockLevel level = stockRepo.findByStoreIdAndVariantId(req.storeId(), req.variantId()).orElseGet(() -> {
            StockLevel s = new StockLevel(); s.setStoreId(req.storeId()); s.setVariantId(req.variantId()); s.setOnHand(0); s.setReserved(0); return s;
        });
        level.setOnHand(level.getOnHand() + req.quantity());
        stockRepo.save(level);
        StockMovement m = new StockMovement(); m.setStoreId(req.storeId()); m.setVariantId(req.variantId()); m.setQuantity(req.quantity()); m.setReason(req.reason());
        m = movementRepo.save(m);
        return new StockMovementResponse(m.getId(), m.getStoreId(), m.getVariantId(), m.getQuantity(), m.getReason(), m.getReferenceId());
    }

    @Transactional(readOnly = true)
    public List<StockLevelResponse> levelsForStore(UUID storeId) {
        storeGuard.check(storeId);
        return stockRepo.findByStoreId(storeId).stream().map(s -> new StockLevelResponse(s.getId(), s.getStoreId(), s.getVariantId(), s.getOnHand(), s.getReserved())).toList();
    }

    @Transactional(readOnly = true)
    public org.knnk.pos.common.web.PageResponse<StockMovementResponse> movementsForStore(UUID storeId, org.springframework.data.domain.Pageable pageable) {
        storeGuard.check(storeId);
        return org.knnk.pos.common.web.PageResponse.of(movementRepo.findByStoreId(storeId, pageable),
                m -> new StockMovementResponse(m.getId(), m.getStoreId(), m.getVariantId(), m.getQuantity(), m.getReason(), m.getReferenceId()));
    }

    public PurchaseOrderResponse createPurchaseOrder(CreatePurchaseOrderRequest req) {
        PurchaseOrder po = new PurchaseOrder(); po.setStoreId(req.storeId()); po.setSupplierName(req.supplierName()); po.setExpectedDate(req.expectedDate()); po.setStatus("DRAFT");
        po = poRepo.save(po);
        if (req.lines() != null) {
            for (var l : req.lines()) {
                PurchaseOrderLine line = new PurchaseOrderLine(); line.setPurchaseOrderId(po.getId()); line.setVariantId(l.variantId()); line.setQuantity(l.quantity()); line.setUnitCost(l.unitCost());
                polRepo.save(line);
            }
        }
        return getPurchaseOrder(po.getId());
    }

    @Transactional(readOnly = true)
    public PurchaseOrderResponse getPurchaseOrder(UUID id) {
        PurchaseOrder po = poRepo.findById(id).orElseThrow(() -> new NotFoundException("Purchase order not found: " + id));
        storeGuard.check(po.getStoreId());
        List<PurchaseOrderResponse.Line> lines = polRepo.findByPurchaseOrderId(id).stream().map(l -> new PurchaseOrderResponse.Line(l.getId(), l.getVariantId(), l.getQuantity(), l.getUnitCost())).toList();
        return new PurchaseOrderResponse(po.getId(), po.getStoreId(), po.getSupplierName(), po.getStatus(), po.getExpectedDate(), lines);
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderResponse> listPurchaseOrders(UUID storeId) {
        storeGuard.check(storeId);
        return poRepo.findByStoreId(storeId).stream().map(po -> getPurchaseOrder(po.getId())).toList();
    }

    public TransferResponse createTransfer(CreateTransferRequest req) {
        StockTransfer t = new StockTransfer(); t.setFromStoreId(req.fromStoreId()); t.setToStoreId(req.toStoreId()); t.setStatus("DRAFT");
        t = transferRepo.save(t); return new TransferResponse(t.getId(), t.getFromStoreId(), t.getToStoreId(), t.getStatus());
    }
    @Transactional(readOnly = true) public TransferResponse getTransfer(UUID id) {
        StockTransfer t = transferRepo.findById(id).orElseThrow(() -> new NotFoundException("Transfer not found: " + id));
        storeGuard.checkAny(t.getFromStoreId(), t.getToStoreId());
        return new TransferResponse(t.getId(), t.getFromStoreId(), t.getToStoreId(), t.getStatus());
    }

    public StocktakeResponse createStocktake(CreateStocktakeRequest req) {
        Stocktake s = new Stocktake(); s.setStoreId(req.storeId()); s.setNotes(req.notes()); s.setStatus("IN_PROGRESS");
        s = stocktakeRepo.save(s); return new StocktakeResponse(s.getId(), s.getStoreId(), s.getStatus(), s.getNotes());
    }
    @Transactional(readOnly = true) public List<StocktakeResponse> listStocktakes(UUID storeId) {
        storeGuard.check(storeId);
        return stocktakeRepo.findByStoreId(storeId).stream().map(s -> new StocktakeResponse(s.getId(), s.getStoreId(), s.getStatus(), s.getNotes())).toList();
    }
}
