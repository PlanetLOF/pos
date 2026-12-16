package org.knnk.pos.accounting.domain;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;
import org.knnk.pos.common.domain.StoreScopedEntity;
@Entity @Table(name="journal_entries")
public class JournalEntry extends StoreScopedEntity {
    @Column(nullable=false) private LocalDate date;
    @Column(nullable=false) private String description;
    @Column(name="reference_type") private String referenceType;
    @Column(name="reference_id") private UUID referenceId;
    public LocalDate getDate() { return date; } public void setDate(LocalDate date) { this.date = date; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public String getReferenceType() { return referenceType; } public void setReferenceType(String referenceType) { this.referenceType = referenceType; }
    public UUID getReferenceId() { return referenceId; } public void setReferenceId(UUID referenceId) { this.referenceId = referenceId; }
}
