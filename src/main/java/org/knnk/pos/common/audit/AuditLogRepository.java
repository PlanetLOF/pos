package org.knnk.pos.common.audit;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    org.springframework.data.domain.Page<AuditLog> findByStoreId(UUID storeId, org.springframework.data.domain.Pageable pageable);
}
