package org.knnk.pos.rfid.repo;

import java.util.List;
import java.util.UUID;
import org.knnk.pos.rfid.domain.RfidScanRead;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RfidScanReadRepository extends JpaRepository<RfidScanRead, UUID> {
    List<RfidScanRead> findBySessionId(UUID sessionId);
}
