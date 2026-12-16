package org.knnk.pos.catalog.web;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.knnk.pos.catalog.dto.CatalogDtos.*;
import org.knnk.pos.catalog.service.CatalogService;

@RestController
@RequestMapping("/api/v1")
public class CatalogController {
    private final CatalogService service;
    public CatalogController(CatalogService service) { this.service = service; }

    @PostMapping("/products") @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody CreateProductRequest req) { return service.createProduct(req); }
    @GetMapping("/products") public org.knnk.pos.common.web.PageResponse<ProductResponse> listProducts(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.listProducts(org.knnk.pos.common.web.PageRequests.newestFirst(page, size));
    }
    @GetMapping("/products/{id}") public ProductResponse getProduct(@PathVariable UUID id) { return service.getProduct(id); }

    @PostMapping("/variants") @ResponseStatus(HttpStatus.CREATED)
    public VariantResponse createVariant(@Valid @RequestBody CreateVariantRequest req) { return service.createVariant(req); }
    @GetMapping("/products/{productId}/variants") public List<VariantResponse> listVariants(@PathVariable UUID productId) { return service.listVariants(productId); }

    @PostMapping("/barcodes") @ResponseStatus(HttpStatus.CREATED)
    public BarcodeResponse createBarcode(@Valid @RequestBody CreateBarcodeRequest req) { return service.createBarcode(req); }
    @GetMapping("/barcodes/{value}") public BarcodeResponse lookupBarcode(@PathVariable String value) { return service.lookupBarcode(value); }

    @PostMapping("/rfid-tags") @ResponseStatus(HttpStatus.CREATED)
    public RfidTagResponse registerRfidTag(@Valid @RequestBody RegisterRfidTagRequest req) { return service.registerRfidTag(req); }
    @GetMapping("/rfid-tags/{epc}") public RfidTagResponse getRfidTag(@PathVariable String epc) { return service.getRfidTagByEpc(epc); }
}
