package org.knnk.pos.promotions.web;
import jakarta.validation.Valid; import java.util.List; import java.util.UUID;
import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
import org.knnk.pos.promotions.dto.PromotionDtos.*; import org.knnk.pos.promotions.service.PromotionService;
@RestController @RequestMapping("/api/v1/promotions")
public class PromotionController {
    private final PromotionService service; public PromotionController(PromotionService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public PromotionResponse create(@Valid @RequestBody CreatePromotionRequest req) { return service.createPromotion(req); }
    @GetMapping("/store/{storeId}") public List<PromotionResponse> list(@PathVariable UUID storeId) { return service.list(storeId); }
    @PostMapping("/coupons") @ResponseStatus(HttpStatus.CREATED) public CouponResponse createCoupon(@Valid @RequestBody CreateCouponRequest req) { return service.createCoupon(req); }
    @GetMapping("/coupons/{code}") public CouponResponse getCoupon(@PathVariable String code) { return service.getCoupon(code); }
}
