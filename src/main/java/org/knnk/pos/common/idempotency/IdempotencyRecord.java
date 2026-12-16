package org.knnk.pos.common.idempotency;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.UUID;
import org.knnk.pos.common.domain.BaseEntity;

@Entity
@Table(name = "idempotency_records",
        uniqueConstraints = @UniqueConstraint(name = "uk_idempotency_key_operation", columnNames = {"idem_key", "operation"}))
public class IdempotencyRecord extends BaseEntity {

    @Column(name = "idem_key", nullable = false, length = 128)
    private String key;

    @Column(nullable = false, length = 64)
    private String operation;

    @Column(name = "resource_id", nullable = false)
    private UUID resourceId;

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }
    public UUID getResourceId() { return resourceId; }
    public void setResourceId(UUID resourceId) { this.resourceId = resourceId; }
}
