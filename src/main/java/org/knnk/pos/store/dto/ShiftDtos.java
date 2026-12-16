package org.knnk.pos.store.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class ShiftDtos {
    public record OpenShiftRequest(@NotNull UUID storeId, @NotNull UUID registerId, @NotNull UUID employeeId,
                                   @NotNull BigDecimal openingFloat) {}
    public record CloseShiftRequest(@NotNull BigDecimal closingCount) {}
    public record ShiftResponse(UUID id, UUID storeId, UUID registerId, UUID employeeId, BigDecimal openingFloat,
                                BigDecimal closingCount, String status, Instant openedAt, Instant closedAt,
                                BigDecimal cashSales, BigDecimal totalSales, long saleCount,
                                BigDecimal cashRefunds, BigDecimal expectedCash, BigDecimal variance) {}
}
