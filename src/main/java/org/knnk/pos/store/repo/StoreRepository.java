package org.knnk.pos.store.repo;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.store.domain.Store;
public interface StoreRepository extends JpaRepository<Store, UUID> {
    
}
