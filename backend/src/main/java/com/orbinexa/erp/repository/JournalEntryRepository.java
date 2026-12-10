package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.JournalEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> {

    Optional<JournalEntry> findBySourceTypeAndSourceIdAndStatus(String sourceType, Long sourceId, JournalEntry.Status status);

    @Query("SELECT DISTINCT j FROM JournalEntry j LEFT JOIN FETCH j.lines ORDER BY j.id DESC")
    List<JournalEntry> findAllWithLines();

    @Query("SELECT j.id FROM JournalEntry j " +
           "WHERE (:status IS NULL OR j.status = :status) " +
           "AND (:search IS NULL OR LOWER(j.jvNo) LIKE LOWER(CONCAT(:search, '%')) " +
           "     OR LOWER(j.sourceType) LIKE LOWER(CONCAT(:search, '%'))) " +
           "ORDER BY j.id DESC")
    Page<Long> findPagedIds(
            @Param("status") JournalEntry.Status status,
            @Param("search") String search,
            Pageable pageable);

    @Query("SELECT DISTINCT j FROM JournalEntry j LEFT JOIN FETCH j.lines WHERE j.id IN :ids ORDER BY j.id DESC")
    List<JournalEntry> findByIdInWithLines(@Param("ids") List<Long> ids);

    @Query("SELECT l.accountCode, COALESCE(SUM(l.debit), 0), COALESCE(SUM(l.credit), 0) " +
           "FROM JournalEntryLine l GROUP BY l.accountCode")
    List<Object[]> getAccountTrialBalanceAggregates();
}
