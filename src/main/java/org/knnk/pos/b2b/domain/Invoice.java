package org.knnk.pos.b2b.domain;
import jakarta.persistence.*;
import java.math.BigDecimal; import java.time.LocalDate; import java.util.UUID;
import org.knnk.pos.common.domain.StoreScopedEntity;
@Entity @Table(name="invoices")
public class Invoice extends StoreScopedEntity {
    @Column(name="account_id", nullable=false) private UUID accountId;
    @Column(name="quote_id") private UUID quoteId;
    @Column(nullable=false, length=32) private String status = "DRAFT"; // DRAFT, ISSUED, PAID, OVERDUE, VOID
    @Column(name="total_amount", nullable=false, precision=19, scale=4) private BigDecimal totalAmount = BigDecimal.ZERO;
    @Column(nullable=false, length=3) private String currency = "USD";
    @Column(name="due_date") private LocalDate dueDate;
    public UUID getAccountId() { return accountId; } public void setAccountId(UUID accountId) { this.accountId = accountId; }
    public UUID getQuoteId() { return quoteId; } public void setQuoteId(UUID quoteId) { this.quoteId = quoteId; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public BigDecimal getTotalAmount() { return totalAmount; } public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getCurrency() { return currency; } public void setCurrency(String currency) { this.currency = currency; }
    public LocalDate getDueDate() { return dueDate; } public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}
