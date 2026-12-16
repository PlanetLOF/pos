package org.knnk.pos.tax.repo;

import java.util.UUID;
import org.knnk.pos.tax.domain.TaxRate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxRateRepository extends JpaRepository<TaxRate, UUID> {
}
