package org.knnk.pos.store.repo;

import java.util.List;
import java.util.UUID;
import org.knnk.pos.store.domain.Shift;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShiftRepository extends JpaRepository<Shift, UUID> {
    List<Shift> findByStoreId(UUID storeId);
}
