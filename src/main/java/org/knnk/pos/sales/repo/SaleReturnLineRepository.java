package org.knnk.pos.sales.repo;

import java.util.UUID;
import org.knnk.pos.sales.domain.SaleReturnLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SaleReturnLineRepository extends JpaRepository<SaleReturnLine, UUID> {

    @Query("""
            select coalesce(sum(l.quantity), 0) from SaleReturnLine l
            where l.variantId = :variantId
              and l.saleReturnId in (select r.id from SaleReturn r where r.saleId = :saleId)
            """)
    long returnedQuantity(@Param("variantId") UUID variantId, @Param("saleId") UUID saleId);
}
