package com.orbinexa.erp.controller;

import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.service.FinancialReportService;
import com.orbinexa.erp.service.FinancialSettlementService;
import com.orbinexa.erp.service.JournalService;
import com.orbinexa.erp.service.VoucherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/accounting")
@RequiredArgsConstructor
public class AccountingController {

    private final JournalService journalService;
    private final VoucherService voucherService;
    private final FinancialReportService financialReportService;
    private final FinancialSettlementService settlementService;

    @GetMapping("/accounts")
    public List<ChartOfAccount> getAccounts() {
        return financialReportService.getChartOfAccounts();
    }

    @GetMapping("/vouchers")
    public List<Voucher> getVouchers() {
        return voucherService.getAllVouchers();
    }

    @GetMapping("/vouchers/paged")
    public PagedResponse<Voucher> getVouchersPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Voucher.VoucherType voucherType,
            @RequestParam(required = false) Voucher.Status status) {
        return voucherService.getVouchersPaged(page, size, search, voucherType, status);
    }

    @PostMapping("/vouchers")
    @PreAuthorize("hasAuthority('PERM_VCH')")
    public Voucher createVoucher(@Valid @RequestBody VoucherRequest req) {
        return voucherService.createVoucher(req);
    }

    @PostMapping("/vouchers/{id}/cancel")
    @PreAuthorize("hasAuthority('PERM_VCH')")
    public ResponseEntity<Void> cancelVoucher(@PathVariable Long id) {
        voucherService.cancelVoucher(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/journals")
    @PreAuthorize("hasAuthority('PERM_GL')")
    public List<JournalEntry> getJournals() {
        return journalService.getAllJournals();
    }

    @GetMapping("/journals/paged")
    @PreAuthorize("hasAuthority('PERM_GL')")
    public PagedResponse<JournalEntry> getJournalsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) JournalEntry.Status status) {
        return journalService.getJournalsPaged(page, size, search, status);
    }

    @PostMapping("/journals/manual")
    @PreAuthorize("hasAuthority('PERM_VCH')")
    public ResponseEntity<Void> createManualJournal(@Valid @RequestBody ManualJournalRequest req) {
        journalService.createManualJournal(req);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAuthority('PERM_GL')")
    public Map<String, Object> getSummary() {
        return financialReportService.getFinancialSummary();
    }

    // --- Centralized Supplier Payables (P2P Settlements in Finance Module) ---
    @GetMapping("/payables")
    @PreAuthorize("hasAuthority('PERM_GL') or hasAuthority('PERM_VCH') or hasAuthority('PERM_ADM') or hasRole('Admin')")
    public List<PurchaseInvoice> getSupplierPayables() {
        return settlementService.getSupplierPayableInvoices();
    }

    @GetMapping("/payables/paged")
    @PreAuthorize("hasAuthority('PERM_GL') or hasAuthority('PERM_VCH') or hasAuthority('PERM_ADM') or hasRole('Admin')")
    public PagedResponse<PurchaseInvoice> getSupplierPayablesPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PurchaseInvoice.PaymentStatus paymentStatus) {
        return settlementService.getSupplierPayableInvoicesPaged(page, size, search, paymentStatus);
    }

    @GetMapping("/payables/summary")
    @PreAuthorize("hasAuthority('PERM_GL') or hasAuthority('PERM_VCH') or hasAuthority('PERM_ADM') or hasRole('Admin')")
    public List<SupplierPaymentSummary> getSupplierPayableSummary() {
        return settlementService.getSupplierPaymentSummary();
    }

    @PostMapping("/payables/{invoiceId}/pay")
    @PreAuthorize("hasAuthority('PERM_VCH') or hasAuthority('PERM_ADM') or hasRole('Admin')")
    public PurchaseInvoice paySupplierInvoice(@PathVariable Long invoiceId, @Valid @RequestBody InvoicePaymentRequest req) {
        return settlementService.payPurchaseInvoice(invoiceId, req);
    }

    // --- Centralized Customer Receivables (O2C Collections in Finance Module) ---
    @GetMapping("/receivables")
    @PreAuthorize("hasAuthority('PERM_GL') or hasAuthority('PERM_VCH') or hasAuthority('PERM_ADM') or hasRole('Admin')")
    public List<SalesInvoice> getCustomerReceivables() {
        return settlementService.getCustomerReceivableInvoices();
    }

    @GetMapping("/receivables/paged")
    @PreAuthorize("hasAuthority('PERM_GL') or hasAuthority('PERM_VCH') or hasAuthority('PERM_ADM') or hasRole('Admin')")
    public PagedResponse<SalesInvoice> getCustomerReceivablesPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) SalesInvoice.PaymentStatus paymentStatus) {
        return settlementService.getCustomerReceivableInvoicesPaged(page, size, search, paymentStatus);
    }

    @GetMapping("/receivables/summary")
    @PreAuthorize("hasAuthority('PERM_GL') or hasAuthority('PERM_VCH') or hasAuthority('PERM_ADM') or hasRole('Admin')")
    public List<CustomerPaymentSummary> getCustomerReceivableSummary() {
        return settlementService.getCustomerPaymentSummary();
    }

    @PostMapping("/receivables/{invoiceId}/collect")
    @PreAuthorize("hasAuthority('PERM_VCH') or hasAuthority('PERM_ADM') or hasRole('Admin')")
    public SalesInvoice collectCustomerInvoice(@PathVariable Long invoiceId, @Valid @RequestBody InvoicePaymentRequest req) {
        return settlementService.collectSalesInvoice(invoiceId, req);
    }
}
