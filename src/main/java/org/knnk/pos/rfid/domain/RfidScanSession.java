package org.knnk.pos.rfid.domain;
import jakarta.persistence.*;
import java.time.Instant; import java.util.UUID;
import org.knnk.pos.common.domain.StoreScopedEntity;
@Entity @Table(name="rfid_scan_sessions")
public class RfidScanSession extends StoreScopedEntity {
    @Column(name="reader_id", nullable=false) private UUID readerId;
    @Column(nullable=false, length=32) private String type; // INVENTORY_COUNT, RECEIVING, CHECKOUT
    @Column(nullable=false, length=32) private String status = "OPEN"; // OPEN, CLOSED
    @Column(name="started_at", nullable=false) private Instant startedAt = Instant.now();
    @Column(name="ended_at") private Instant endedAt;
    @Column(name="tags_count", nullable=false) private int tagsCount = 0;
    public UUID getReaderId() { return readerId; } public void setReaderId(UUID readerId) { this.readerId = readerId; }
    public String getType() { return type; } public void setType(String type) { this.type = type; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public Instant getStartedAt() { return startedAt; } public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getEndedAt() { return endedAt; } public void setEndedAt(Instant endedAt) { this.endedAt = endedAt; }
    public int getTagsCount() { return tagsCount; } public void setTagsCount(int tagsCount) { this.tagsCount = tagsCount; }
}
