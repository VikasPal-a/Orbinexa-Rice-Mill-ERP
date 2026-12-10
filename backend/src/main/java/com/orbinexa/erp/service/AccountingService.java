package com.orbinexa.erp.service;
import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import java.math.BigDecimal;
import java.util.*;

public interface AccountingService {
    void postJournal(String sourceType, Long sourceId, List<JournalLineSpec> lines);
    void reverseJournal(String sourceType, Long sourceId);
    Voucher createVoucher(VoucherRequest request);
    void cancelVoucher(Long voucherId);
    void createManualJournal(ManualJournalRequest request);
    List<Voucher> getAllVouchers();
    PagedResponse<Voucher> getVouchersPaged(int page, int size, String search, Voucher.VoucherType voucherType, Voucher.Status status);
    List<JournalEntry> getAllJournals();
    PagedResponse<JournalEntry> getJournalsPaged(int page, int size, String search, JournalEntry.Status status);
    List<ChartOfAccount> getChartOfAccounts();
    Map<String, Object> getFinancialSummary();
    record JournalLineSpec(Integer accountCode, BigDecimal debit, BigDecimal credit, String partyType, Long partyId) {}
}
