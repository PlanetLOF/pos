package org.knnk.pos.accounting.domain;
import jakarta.persistence.*;
import java.math.BigDecimal; import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;
@Entity @Table(name="journal_lines")
public class JournalLine extends BaseEntity {
    @Column(name="journal_entry_id", nullable=false) private UUID journalEntryId;
    @Column(name="ledger_account_id", nullable=false) private UUID ledgerAccountId;
    @Column(nullable=false, precision=19, scale=4) private BigDecimal debit = BigDecimal.ZERO;
    @Column(nullable=false, precision=19, scale=4) private BigDecimal credit = BigDecimal.ZERO;
    public UUID getJournalEntryId() { return journalEntryId; } public void setJournalEntryId(UUID journalEntryId) { this.journalEntryId = journalEntryId; }
    public UUID getLedgerAccountId() { return ledgerAccountId; } public void setLedgerAccountId(UUID ledgerAccountId) { this.ledgerAccountId = ledgerAccountId; }
    public BigDecimal getDebit() { return debit; } public void setDebit(BigDecimal debit) { this.debit = debit; }
    public BigDecimal getCredit() { return credit; } public void setCredit(BigDecimal credit) { this.credit = credit; }
}
