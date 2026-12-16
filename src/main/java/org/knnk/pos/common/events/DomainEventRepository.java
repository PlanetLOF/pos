package org.knnk.pos.common.events;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DomainEventRepository extends JpaRepository<DomainEventRecord, UUID> {
    List<DomainEventRecord> findTop50ByStatusOrderByCreatedAtAsc(String status);
    long countByStatus(String status);
}
