package org.knnk.pos.promotions.repo;
import java.util.Optional; import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.promotions.domain.Coupon;
public interface CouponRepository extends JpaRepository<Coupon, UUID> { Optional<Coupon> findByCode(String code); }
