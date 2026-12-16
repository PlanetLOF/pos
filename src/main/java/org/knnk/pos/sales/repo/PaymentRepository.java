package org.knnk.pos.sales.repo;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.knnk.pos.sales.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    List<Payment> findBySaleId(UUID saleId);

    @Query("""
            select coalesce(sum(p.amount), 0) from Payment p
            where upper(p.method) = 'CASH'
              and p.saleId in (select s.id from Sale s where s.shiftId = :shiftId)
            """)
    BigDecimal sumCashForShift(@Param("shiftId") UUID shiftId);

    @Query("""
            select coalesce(sum(p.amount), 0) from Payment p
            where p.saleId in (select s.id from Sale s where s.shiftId = :shiftId)
            """)
    BigDecimal sumTotalForShift(@Param("shiftId") UUID shiftId);
}
