package com.orbinexa.erp.repository;
import com.orbinexa.erp.entity.JournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> { Optional<JournalEntry> findBySourceTypeAndSourceIdAndStatus(String sourceType, Long sourceId, JournalEntry.Status status); }
