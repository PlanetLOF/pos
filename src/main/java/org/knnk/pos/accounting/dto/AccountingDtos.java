package org.knnk.pos.accounting.dto;
import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal; import java.time.LocalDate; import java.util.List; import java.util.UUID;
public class AccountingDtos {
    public record CreateLedgerAccountRequest(@NotBlank String code, @NotBlank String name, @NotBlank String type) {}
    public record LedgerAccountResponse(UUID id, String code, String name, String type) {}
    public record JournalLineRequest(@NotNull UUID ledgerAccountId, @NotNull BigDecimal debit, @NotNull BigDecimal credit) {}
    public record CreateJournalEntryRequest(@NotNull UUID storeId, @NotNull LocalDate date, @NotBlank String description, String referenceType, UUID referenceId, @NotNull List<JournalLineRequest> lines) {}
    public record JournalLineResponse(UUID id, UUID ledgerAccountId, BigDecimal debit, BigDecimal credit) {}
    public record JournalEntryResponse(UUID id, UUID storeId, LocalDate date, String description, String referenceType, UUID referenceId, List<JournalLineResponse> lines) {}
    public record CreateTaxRateRequest(@NotBlank String name, @NotNull BigDecimal rate) {}
    public record TaxRateResponse(UUID id, String name, BigDecimal rate, boolean active) {}
}
