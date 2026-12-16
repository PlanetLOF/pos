package org.knnk.pos.sales.service;

import java.util.UUID;
import org.knnk.pos.sales.repo.PaymentRepository;
import org.knnk.pos.sales.repo.SaleReturnRepository;
import org.knnk.pos.sales.repo.SaleRepository;
import org.knnk.pos.store.service.CashSummaryPort;
import org.springframework.stereotype.Component;

/** Projects sales data into the store module's drawer reconciliation view. */
@Component
public class SalesCashSummaryAdapter implements CashSummaryPort {

    private final PaymentRepository paymentRepository;
    private final SaleRepository saleRepository;
    private final SaleReturnRepository saleReturnRepository;

    public SalesCashSummaryAdapter(PaymentRepository paymentRepository, SaleRepository saleRepository,
            SaleReturnRepository saleReturnRepository) {
        this.paymentRepository = paymentRepository;
        this.saleRepository = saleRepository;
        this.saleReturnRepository = saleReturnRepository;
    }

    @Override
    public CashSummary cashSummaryForShift(UUID shiftId) {
        return new CashSummary(
                paymentRepository.sumCashForShift(shiftId),
                paymentRepository.sumTotalForShift(shiftId),
                saleRepository.countByShiftId(shiftId),
                saleReturnRepository.sumCashRefundsForShift(shiftId));
    }
}
