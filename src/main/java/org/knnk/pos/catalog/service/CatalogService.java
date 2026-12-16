package org.knnk.pos.catalog.service;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.knnk.pos.catalog.domain.*;
import org.knnk.pos.catalog.dto.CatalogDtos.*;
import org.knnk.pos.catalog.repo.*;
import org.knnk.pos.common.web.NotFoundException;

@Service
@Transactional
public class CatalogService {
    private final ProductRepository productRepo; private final VariantRepository variantRepo;
    private final BarcodeRepository barcodeRepo; private final RfidTagRepository rfidTagRepo;
    public CatalogService(ProductRepository productRepo, VariantRepository variantRepo, BarcodeRepository barcodeRepo, RfidTagRepository rfidTagRepo) {
        this.productRepo = productRepo; this.variantRepo = variantRepo; this.barcodeRepo = barcodeRepo; this.rfidTagRepo = rfidTagRepo;
    }
    public ProductResponse createProduct(CreateProductRequest req) {
        Product p = new Product(); p.setSku(req.sku()); p.setName(req.name()); p.setDescription(req.description());
        p = productRepo.save(p); return toP(p);
    }
    @Transactional(readOnly = true) public org.knnk.pos.common.web.PageResponse<ProductResponse> listProducts(org.springframework.data.domain.Pageable pageable) {
        return org.knnk.pos.common.web.PageResponse.of(productRepo.findAll(pageable), this::toP);
    }
    @Transactional(readOnly = true) public ProductResponse getProduct(UUID id) { return toP(productRepo.findById(id).orElseThrow(() -> new NotFoundException("Product not found: "+id))); }
    public VariantResponse createVariant(CreateVariantRequest req) {
        productRepo.findById(req.productId()).orElseThrow(() -> new NotFoundException("Product not found: "+req.productId()));
        Variant v = new Variant(); v.setProductId(req.productId()); v.setName(req.name()); v.setPrice(req.price()); v.setCurrency(req.currency()); v.setTaxRateId(req.taxRateId());
        if (req.unitCost() != null) v.setUnitCost(req.unitCost());
        return toV(variantRepo.save(v));
    }
    @Transactional(readOnly = true) public List<VariantResponse> listVariants(UUID productId) { return variantRepo.findByProductId(productId).stream().map(this::toV).toList(); }
    public BarcodeResponse createBarcode(CreateBarcodeRequest req) {
        variantRepo.findById(req.variantId()).orElseThrow(() -> new NotFoundException("Variant not found: "+req.variantId()));
        Barcode b = new Barcode(); b.setVariantId(req.variantId()); b.setValue(req.value()); return toB(barcodeRepo.save(b));
    }
    @Transactional(readOnly = true) public BarcodeResponse lookupBarcode(String value) {
        return toB(barcodeRepo.findByValue(value).orElseThrow(() -> new NotFoundException("Barcode not found: "+value)));
    }
    public RfidTagResponse registerRfidTag(RegisterRfidTagRequest req) {
        variantRepo.findById(req.variantId()).orElseThrow(() -> new NotFoundException("Variant not found: "+req.variantId()));
        RfidTag t = new RfidTag(); t.setVariantId(req.variantId()); t.setEpc(req.epc()); t.setStatus("ACTIVE"); return toT(rfidTagRepo.save(t));
    }
    @Transactional(readOnly = true) public RfidTagResponse getRfidTagByEpc(String epc) {
        return toT(rfidTagRepo.findByEpc(epc).orElseThrow(() -> new NotFoundException("RFID tag not found: "+epc)));
    }
    private ProductResponse toP(Product p) { return new ProductResponse(p.getId(), p.getSku(), p.getName(), p.getDescription(), p.isActive()); }
    private VariantResponse toV(Variant v) { return new VariantResponse(v.getId(), v.getProductId(), v.getName(), v.getPrice(), v.getCurrency(), v.getTaxRateId(), v.getUnitCost()); }
    private BarcodeResponse toB(Barcode b) { return new BarcodeResponse(b.getId(), b.getVariantId(), b.getValue()); }
    private RfidTagResponse toT(RfidTag t) { return new RfidTagResponse(t.getId(), t.getVariantId(), t.getEpc(), t.getStatus()); }
}
