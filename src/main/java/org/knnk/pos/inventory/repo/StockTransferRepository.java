package org.knnk.pos.inventory.repo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.inventory.domain.StockTransfer;
public interface StockTransferRepository extends JpaRepository<StockTransfer, UUID> {  }
