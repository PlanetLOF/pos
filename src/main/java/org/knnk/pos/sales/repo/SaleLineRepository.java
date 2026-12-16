package org.knnk.pos.sales.repo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.sales.domain.SaleLine;
public interface SaleLineRepository extends JpaRepository<SaleLine, UUID> { java.util.List<SaleLine> findBySaleId(java.util.UUID saleId); }
