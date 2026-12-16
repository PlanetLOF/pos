package org.knnk.pos.ecommerce.domain;
import jakarta.persistence.*;
import java.time.Instant; import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;
@Entity @Table(name="sync_jobs")
public class SyncJob extends BaseEntity {
    @Column(name="channel_id", nullable=false) private UUID channelId;
    @Column(nullable=false, length=32) private String type; // CATALOG, INVENTORY, ORDERS
    @Column(nullable=false, length=32) private String status = "PENDING"; // PENDING, RUNNING, SUCCESS, FAILED
    @Column(name="started_at") private Instant startedAt;
    @Column(name="finished_at") private Instant finishedAt;
    private String message;
    public UUID getChannelId() { return channelId; } public void setChannelId(UUID channelId) { this.channelId = channelId; }
    public String getType() { return type; } public void setType(String type) { this.type = type; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public Instant getStartedAt() { return startedAt; } public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getFinishedAt() { return finishedAt; } public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }
    public String getMessage() { return message; } public void setMessage(String message) { this.message = message; }
}
