package org.knnk.pos.inventory.repo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.inventory.domain.Stocktake;
public interface StocktakeRepository extends JpaRepository<Stocktake, UUID> { java.util.List<Stocktake> findByStoreId(java.util.UUID storeId); }
