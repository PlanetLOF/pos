package org.knnk.pos.accounting.repo;

import java.util.List;
import java.util.UUID;
import org.knnk.pos.accounting.domain.JournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, UUID> {
    org.springframework.data.domain.Page<JournalEntry> findByStoreId(UUID storeId, org.springframework.data.domain.Pageable pageable);
    boolean existsByReferenceTypeAndReferenceId(String referenceType, UUID referenceId);
}
