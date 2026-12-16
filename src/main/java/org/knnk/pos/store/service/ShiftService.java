package org.knnk.pos.store.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.knnk.pos.common.context.StoreAccessGuard;
import org.knnk.pos.common.web.BusinessRuleException;
import org.knnk.pos.common.web.NotFoundException;
import org.knnk.pos.store.domain.Register;
import org.knnk.pos.store.domain.Shift;
import org.knnk.pos.store.dto.ShiftDtos.CloseShiftRequest;
import org.knnk.pos.store.dto.ShiftDtos.OpenShiftRequest;
import org.knnk.pos.store.dto.ShiftDtos.ShiftResponse;
import org.knnk.pos.store.repo.EmployeeRepository;
import org.knnk.pos.store.repo.RegisterRepository;
import org.knnk.pos.store.repo.ShiftRepository;
import org.knnk.pos.store.repo.StoreRepository;
import org.knnk.pos.store.service.CashSummaryPort.CashSummary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final StoreRepository storeRepository;
    private final RegisterRepository registerRepository;
    private final EmployeeRepository employeeRepository;
    private final StoreAccessGuard storeGuard;
    private final CashSummaryPort cashSummaryPort;

    public ShiftService(ShiftRepository shiftRepository, StoreRepository storeRepository,
            RegisterRepository registerRepository, EmployeeRepository employeeRepository,
            StoreAccessGuard storeGuard, CashSummaryPort cashSummaryPort) {
        this.shiftRepository = shiftRepository;
        this.storeRepository = storeRepository;
        this.registerRepository = registerRepository;
        this.employeeRepository = employeeRepository;
        this.storeGuard = storeGuard;
        this.cashSummaryPort = cashSummaryPort;
    }

    public ShiftResponse openShift(OpenShiftRequest req) {
        storeGuard.check(req.storeId());
        storeRepository.findById(req.storeId()).orElseThrow(() -> new NotFoundException("Store not found: " + req.storeId()));
        Register register = registerRepository.findById(req.registerId())
                .orElseThrow(() -> new NotFoundException("Register not found: " + req.registerId()));
        if (!register.getStoreId().equals(req.storeId())) {
            throw new BusinessRuleException("Register " + req.registerId() + " does not belong to store " + req.storeId());
        }
        employeeRepository.findById(req.employeeId())
                .orElseThrow(() -> new NotFoundException("Employee not found: " + req.employeeId()));
        Shift shift = new Shift();
        shift.setStoreId(req.storeId());
        shift.setRegisterId(req.registerId());
        shift.setEmployeeId(req.employeeId());
        shift.setOpeningFloat(req.openingFloat());
        shift.setStatus("OPEN");
        shift.setOpenedAt(Instant.now());
        return toResponse(shiftRepository.save(shift));
    }

    public ShiftResponse closeShift(UUID shiftId, CloseShiftRequest req) {
        Shift shift = findShift(shiftId);
        if (!"OPEN".equals(shift.getStatus())) {
            throw new BusinessRuleException("Shift " + shiftId + " is not open");
        }
        CashSummary summary = cashSummaryPort.cashSummaryForShift(shiftId);
        BigDecimal expectedCash = shift.getOpeningFloat().add(summary.cashAmount()).subtract(summary.cashRefunds());
        shift.setExpectedCash(expectedCash);
        shift.setVariance(req.closingCount().subtract(expectedCash));
        shift.setClosingCount(req.closingCount());
        shift.setStatus("CLOSED");
        shift.setClosedAt(Instant.now());
        return toResponse(shiftRepository.save(shift));
    }

    @Transactional(readOnly = true)
    public ShiftResponse getShift(UUID shiftId) {
        return toResponse(findShift(shiftId));
    }

    @Transactional(readOnly = true)
    public List<ShiftResponse> listShifts(UUID storeId) {
        storeGuard.check(storeId);
        return shiftRepository.findByStoreId(storeId).stream().map(this::toResponse).toList();
    }

    private Shift findShift(UUID shiftId) {
        Shift shift = shiftRepository.findById(shiftId).orElseThrow(() -> new NotFoundException("Shift not found: " + shiftId));
        storeGuard.check(shift.getStoreId());
        return shift;
    }

    private ShiftResponse toResponse(Shift s) {
        CashSummary summary = cashSummaryPort.cashSummaryForShift(s.getId());
        BigDecimal expected = s.getExpectedCash();
        BigDecimal variance = s.getVariance();
        if ("OPEN".equals(s.getStatus())) {
            expected = s.getOpeningFloat().add(summary.cashAmount()).subtract(summary.cashRefunds());
            variance = null;
        }
        return new ShiftResponse(s.getId(), s.getStoreId(), s.getRegisterId(), s.getEmployeeId(), s.getOpeningFloat(),
                s.getClosingCount(), s.getStatus(), s.getOpenedAt(), s.getClosedAt(),
                summary.cashAmount(), summary.totalAmount(), summary.saleCount(), summary.cashRefunds(), expected, variance);
    }
}
