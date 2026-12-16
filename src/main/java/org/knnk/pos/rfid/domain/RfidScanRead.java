package org.knnk.pos.rfid.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;

@Entity
@Table(name = "rfid_scan_reads")
public class RfidScanRead extends BaseEntity {

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(nullable = false, length = 128)
    private String epc;

    @Column(name = "variant_id")
    private UUID variantId;

    @Column(name = "read_at", nullable = false)
    private Instant readAt;

    public UUID getSessionId() { return sessionId; }
    public void setSessionId(UUID sessionId) { this.sessionId = sessionId; }
    public String getEpc() { return epc; }
    public void setEpc(String epc) { this.epc = epc; }
    public UUID getVariantId() { return variantId; }
    public void setVariantId(UUID variantId) { this.variantId = variantId; }
    public Instant getReadAt() { return readAt; }
    public void setReadAt(Instant readAt) { this.readAt = readAt; }
}
