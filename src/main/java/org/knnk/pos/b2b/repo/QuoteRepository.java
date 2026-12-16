package org.knnk.pos.b2b.repo;
import java.util.UUID; import org.springframework.data.jpa.repository.JpaRepository; import org.knnk.pos.b2b.domain.Quote;
public interface QuoteRepository extends JpaRepository<Quote, UUID> { java.util.List<Quote> findByStoreId(java.util.UUID storeId); }
