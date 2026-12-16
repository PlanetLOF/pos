package org.knnk.pos.catalog.repo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.catalog.domain.Product;
public interface ProductRepository extends JpaRepository<Product, UUID> {  }
