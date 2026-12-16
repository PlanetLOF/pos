package org.knnk.pos.inventory.domain;
import jakarta.persistence.*;
import org.knnk.pos.common.domain.StoreScopedEntity;
@Entity @Table(name="stocktakes")
public class Stocktake extends StoreScopedEntity {
    @Column(nullable=false, length=32) private String status = "IN_PROGRESS"; // IN_PROGRESS, COMPLETED
    private String notes;
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getNotes() { return notes; } public void setNotes(String notes) { this.notes = notes; }
}
