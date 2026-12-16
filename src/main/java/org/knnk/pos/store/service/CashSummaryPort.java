package org.knnk.pos.store.service;

import java.math.BigDecimal;
import java.util.UUID;

/** Lets the store module reconcile a drawer without depending on the sales module. */
public interface CashSummaryPort {

    CashSummary cashSummaryForShift(UUID shiftId);

    record CashSummary(BigDecimal cashAmount, BigDecimal totalAmount, long saleCount, BigDecimal cashRefunds) {
        public static CashSummary empty() {
            return new CashSummary(BigDecimal.ZERO, BigDecimal.ZERO, 0, BigDecimal.ZERO);
        }
    }
}
