package org.knnk.pos.promotions.repo;
import java.util.List; import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.promotions.domain.Promotion;
public interface PromotionRepository extends JpaRepository<Promotion, UUID> { List<Promotion> findByStoreId(UUID storeId); }
