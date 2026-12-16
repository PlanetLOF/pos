package org.knnk.pos.store.repo;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.store.domain.Register;
public interface RegisterRepository extends JpaRepository<Register, UUID> {
    List<Register> findByStoreId(UUID storeId);
}
