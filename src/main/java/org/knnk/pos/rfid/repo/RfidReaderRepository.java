package org.knnk.pos.rfid.repo;
import java.util.List; import java.util.UUID; import org.springframework.data.jpa.repository.JpaRepository; import org.knnk.pos.rfid.domain.RfidReader;
public interface RfidReaderRepository extends JpaRepository<RfidReader, UUID> { List<RfidReader> findByStoreId(UUID storeId); }
