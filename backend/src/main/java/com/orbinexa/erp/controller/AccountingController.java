package com.orbinexa.erp.controller;
import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.service.AccountingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/accounting") @RequiredArgsConstructor
public class AccountingController {
    private final AccountingService accountingService;
    @GetMapping("/accounts") public List<ChartOfAccount> getAccounts() { return accountingService.getChartOfAccounts(); }
    @GetMapping("/vouchers") public List<Voucher> getVouchers() { return accountingService.getAllVouchers(); }
    @PostMapping("/vouchers") @PreAuthorize("hasAuthority('PERM_VCH')") public Voucher createVoucher(@Valid @RequestBody VoucherRequest req) { return accountingService.createVoucher(req); }
    @PostMapping("/vouchers/{id}/cancel") @PreAuthorize("hasAuthority('PERM_VCH')") public ResponseEntity<Void> cancelVoucher(@PathVariable Long id) { accountingService.cancelVoucher(id); return ResponseEntity.ok().build(); }
    @GetMapping("/journals") @PreAuthorize("hasAuthority('PERM_GL')") public List<JournalEntry> getJournals() { return accountingService.getAllJournals(); }
    @PostMapping("/journals/manual") @PreAuthorize("hasAuthority('PERM_VCH')") public ResponseEntity<Void> createManualJournal(@Valid @RequestBody ManualJournalRequest req) { accountingService.createManualJournal(req); return ResponseEntity.ok().build(); }
    @GetMapping("/summary") @PreAuthorize("hasAuthority('PERM_GL')") public Map<String, Object> getSummary() { return accountingService.getFinancialSummary(); }
}
