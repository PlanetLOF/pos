package org.knnk.pos.b2b.repo;
import java.util.UUID; import org.springframework.data.jpa.repository.JpaRepository; import org.knnk.pos.b2b.domain.Invoice;
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> { java.util.List<Invoice> findByStoreId(java.util.UUID storeId); }
