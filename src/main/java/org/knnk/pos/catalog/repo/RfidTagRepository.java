package org.knnk.pos.catalog.repo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.catalog.domain.RfidTag;
public interface RfidTagRepository extends JpaRepository<RfidTag, UUID> { java.util.Optional<RfidTag> findByEpc(String epc); }
