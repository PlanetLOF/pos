package org.knnk.pos.sales.repo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.sales.domain.SaleReturn;
public interface SaleReturnRepository extends JpaRepository<SaleReturn, UUID> {

    java.util.List<SaleReturn> findBySaleId(java.util.UUID saleId);

    @org.springframework.data.jpa.repository.Query("""
            select coalesce(sum(r.amount), 0) from SaleReturn r
            where r.shiftId = :shiftId and upper(r.refundMethod) = 'CASH'
            """)
    java.math.BigDecimal sumCashRefundsForShift(@org.springframework.data.repository.query.Param("shiftId") java.util.UUID shiftId);
}
