package org.knnk.pos.sales.repo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.sales.domain.Sale;
public interface SaleRepository extends JpaRepository<Sale, UUID> {
    org.springframework.data.domain.Page<Sale> findByStoreId(java.util.UUID storeId, org.springframework.data.domain.Pageable pageable);
    long countByShiftId(java.util.UUID shiftId);
}
