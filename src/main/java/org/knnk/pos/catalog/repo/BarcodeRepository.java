package org.knnk.pos.catalog.repo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.catalog.domain.Barcode;
public interface BarcodeRepository extends JpaRepository<Barcode, UUID> { java.util.Optional<Barcode> findByValue(String value); }
