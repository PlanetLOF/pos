package org.knnk.pos.b2b.dto;
import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal; import java.time.LocalDate; import java.util.UUID;
public class B2BDtos {
    public record CreateAccountRequest(@NotBlank String companyName, String taxId, BigDecimal creditLimit, int paymentTermsDays) {}
    public record AccountResponse(UUID id, String companyName, String taxId, BigDecimal creditLimit, int paymentTermsDays, boolean active) {}
    public record CreateQuoteRequest(@NotNull UUID storeId, @NotNull UUID accountId, @NotNull BigDecimal totalAmount, @NotBlank String currency) {}
    public record QuoteResponse(UUID id, UUID storeId, UUID accountId, String status, BigDecimal totalAmount, String currency) {}
    public record CreateInvoiceRequest(@NotNull UUID storeId, @NotNull UUID accountId, UUID quoteId, @NotNull BigDecimal totalAmount, @NotBlank String currency, LocalDate dueDate) {}
    public record InvoiceResponse(UUID id, UUID storeId, UUID accountId, UUID quoteId, String status, BigDecimal totalAmount, String currency, LocalDate dueDate) {}
}
