package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.ChartOfAccount;
import com.orbinexa.erp.entity.JournalEntry;
import com.orbinexa.erp.entity.Voucher;
import com.orbinexa.erp.service.AccountingService;
import com.orbinexa.erp.service.FinancialReportService;
import com.orbinexa.erp.service.JournalService;
import com.orbinexa.erp.service.VoucherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Facade delegating to SRP/ISP-segregated JournalService, VoucherService, and FinancialReportService
 * (maintaining backwards compatibility).
 */
@Service
@RequiredArgsConstructor
public class AccountingServiceImpl implements AccountingService {

    private final JournalService journalService;
    private final VoucherService voucherService;
    private final FinancialReportService financialReportService;

    @Override public void postJournal(String sourceType, Long sourceId, List<JournalLineSpec> specs) { journalService.postJournal(sourceType, sourceId, specs); }
    @Override public void reverseJournal(String sourceType, Long sourceId) { journalService.reverseJournal(sourceType, sourceId); }
    @Override public void createManualJournal(ManualJournalRequest req) { journalService.createManualJournal(req); }
    @Override public List<JournalEntry> getAllJournals() { return journalService.getAllJournals(); }
    @Override public PagedResponse<JournalEntry> getJournalsPaged(int page, int size, String search, JournalEntry.Status status) { return journalService.getJournalsPaged(page, size, search, status); }

    @Override public Voucher createVoucher(VoucherRequest req) { return voucherService.createVoucher(req); }
    @Override public void cancelVoucher(Long voucherId) { voucherService.cancelVoucher(voucherId); }
    @Override public List<Voucher> getAllVouchers() { return voucherService.getAllVouchers(); }
    @Override public PagedResponse<Voucher> getVouchersPaged(int page, int size, String search, Voucher.VoucherType voucherType, Voucher.Status status) { return voucherService.getVouchersPaged(page, size, search, voucherType, status); }

    @Override public List<ChartOfAccount> getChartOfAccounts() { return financialReportService.getChartOfAccounts(); }
    @Override public Map<String, Object> getFinancialSummary() { return financialReportService.getFinancialSummary(); }
}
