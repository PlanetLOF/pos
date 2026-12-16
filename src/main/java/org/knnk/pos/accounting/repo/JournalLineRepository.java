package org.knnk.pos.accounting.repo;
import java.util.UUID; import org.springframework.data.jpa.repository.JpaRepository; import org.knnk.pos.accounting.domain.JournalLine;
public interface JournalLineRepository extends JpaRepository<JournalLine, UUID> { java.util.List<JournalLine> findByJournalEntryId(java.util.UUID journalEntryId); }
