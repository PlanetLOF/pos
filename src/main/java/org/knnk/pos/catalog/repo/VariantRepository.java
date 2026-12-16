package org.knnk.pos.catalog.repo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.catalog.domain.Variant;
public interface VariantRepository extends JpaRepository<Variant, UUID> { java.util.List<Variant> findByProductId(java.util.UUID productId); }
