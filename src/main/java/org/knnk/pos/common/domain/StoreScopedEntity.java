package org.knnk.pos.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.util.UUID;

@MappedSuperclass
public abstract class StoreScopedEntity extends BaseEntity {

    @Column(name = "store_id", nullable = false)
    private UUID storeId;

    public UUID getStoreId() { return storeId; }
    public void setStoreId(UUID storeId) { this.storeId = storeId; }
}
