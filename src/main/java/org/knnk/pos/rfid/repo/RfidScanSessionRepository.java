package org.knnk.pos.rfid.repo;
import java.util.List; import java.util.UUID; import org.springframework.data.jpa.repository.JpaRepository; import org.knnk.pos.rfid.domain.RfidScanSession;
public interface RfidScanSessionRepository extends JpaRepository<RfidScanSession, UUID> { List<RfidScanSession> findByStoreId(UUID storeId); }
