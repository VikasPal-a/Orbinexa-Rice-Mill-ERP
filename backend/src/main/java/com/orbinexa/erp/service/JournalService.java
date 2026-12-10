package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.ManualJournalRequest;
import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.JournalEntry;
import com.orbinexa.erp.service.AccountingService.JournalLineSpec;

import java.util.List;

/**
 * ISP-segregated service contract for Double-Entry General Ledger Journals and Reversals.
 */
public interface JournalService {
    void postJournal(String sourceType, Long sourceId, List<JournalLineSpec> lines);
    void reverseJournal(String sourceType, Long sourceId);
    void createManualJournal(ManualJournalRequest req);
    List<JournalEntry> getAllJournals();
    PagedResponse<JournalEntry> getJournalsPaged(int page, int size, String search, JournalEntry.Status status);
}

