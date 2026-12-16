package org.knnk.pos.promotions.service;
import java.util.List; import java.util.UUID;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import org.knnk.pos.common.context.StoreAccessGuard;
import org.knnk.pos.common.web.NotFoundException;
import org.knnk.pos.promotions.domain.*; import org.knnk.pos.promotions.dto.PromotionDtos.*; import org.knnk.pos.promotions.repo.*;
@Service @Transactional
public class PromotionService {
    private final PromotionRepository promoRepo; private final CouponRepository couponRepo;
    private final StoreAccessGuard storeGuard;
    public PromotionService(PromotionRepository promoRepo, CouponRepository couponRepo, StoreAccessGuard storeGuard) { this.promoRepo = promoRepo; this.couponRepo = couponRepo; this.storeGuard = storeGuard; }
    public PromotionResponse createPromotion(CreatePromotionRequest req) {
        storeGuard.check(req.storeId());
        Promotion p = new Promotion(); p.setStoreId(req.storeId()); p.setName(req.name()); p.setType(req.type()); p.setValue(req.value()); p.setStartsAt(req.startsAt()); p.setEndsAt(req.endsAt());
        p = promoRepo.save(p); return toP(p);
    }
    @Transactional(readOnly=true) public List<PromotionResponse> list(UUID storeId) { storeGuard.check(storeId); return promoRepo.findByStoreId(storeId).stream().map(this::toP).toList(); }
    public CouponResponse createCoupon(CreateCouponRequest req) {
        promoRepo.findById(req.promotionId()).orElseThrow(() -> new NotFoundException("Promotion not found: " + req.promotionId()));
        Coupon c = new Coupon(); c.setCode(req.code()); c.setPromotionId(req.promotionId()); c.setMaxRedemptions(req.maxRedemptions());
        return toC(couponRepo.save(c));
    }
    @Transactional(readOnly=true) public CouponResponse getCoupon(String code) { return toC(couponRepo.findByCode(code).orElseThrow(() -> new NotFoundException("Coupon not found: " + code))); }
    private PromotionResponse toP(Promotion p) { return new PromotionResponse(p.getId(), p.getStoreId(), p.getName(), p.getType(), p.getValue(), p.getStartsAt(), p.getEndsAt(), p.isActive()); }
    private CouponResponse toC(Coupon c) { return new CouponResponse(c.getId(), c.getCode(), c.getPromotionId(), c.getMaxRedemptions(), c.getRedeemedCount(), c.isActive()); }
}
