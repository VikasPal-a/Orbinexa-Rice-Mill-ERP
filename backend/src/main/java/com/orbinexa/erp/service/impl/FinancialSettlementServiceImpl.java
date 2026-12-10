package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.PurchaseInvoice;
import com.orbinexa.erp.entity.SalesInvoice;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.exceptions.ResourceNotFoundException;
import com.orbinexa.erp.repository.PurchaseInvoiceRepository;
import com.orbinexa.erp.repository.SalesInvoiceRepository;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.service.FinancialSettlementService;
import com.orbinexa.erp.service.PurchaseInvoiceService;
import com.orbinexa.erp.service.VoucherService;
import com.orbinexa.erp.util.PaginationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FinancialSettlementServiceImpl implements FinancialSettlementService {

    private final PurchaseInvoiceRepository piRepo;
    private final SalesInvoiceRepository siRepo;
    private final PurchaseInvoiceService purchaseInvoiceService;
    private final VoucherService voucherService;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseInvoice> getSupplierPayableInvoices() {
        return piRepo.findFiltered(null, null, null).stream()
                .filter(i -> i.getStatus() == PurchaseInvoice.Status.APPROVED || i.getStatus() == PurchaseInvoice.Status.POSTED)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PurchaseInvoice> getSupplierPayableInvoicesPaged(int page, int size, String search, PurchaseInvoice.PaymentStatus paymentStatus) {
        return PagedResponse.of(piRepo.findPaged(
                List.of(PurchaseInvoice.Status.APPROVED, PurchaseInvoice.Status.POSTED),
                paymentStatus,
                null,
                PaginationUtil.normalizeSearch(search),
                PaginationUtil.of(page, size)
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplierPaymentSummary> getSupplierPaymentSummary() {
        return purchaseInvoiceService.getSupplierPaymentSummary();
    }

    @Override
    @Transactional
    public PurchaseInvoice payPurchaseInvoice(Long invoiceId, InvoicePaymentRequest req) {
        return purchaseInvoiceService.recordInvoicePayment(invoiceId, req);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SalesInvoice> getCustomerReceivableInvoices() {
        return siRepo.findFiltered(SalesInvoice.Status.POSTED, null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<SalesInvoice> getCustomerReceivableInvoicesPaged(int page, int size, String search, SalesInvoice.PaymentStatus paymentStatus) {
        return PagedResponse.of(siRepo.findPaged(
                SalesInvoice.Status.POSTED,
                paymentStatus,
                null,
                PaginationUtil.normalizeSearch(search),
                PaginationUtil.of(page, size)
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerPaymentSummary> getCustomerPaymentSummary() {
        return siRepo.getCustomerPaymentSummaryRows().stream()
                .map(row -> new CustomerPaymentSummary(
                        (Long) row[0],
                        (String) row[1],
                        (String) row[2],
                        (Long) row[3],
                        (BigDecimal) row[4],
                        (BigDecimal) row[5],
                        (BigDecimal) row[6]
                ))
                .toList();
    }

    @Override
    @Transactional
    public SalesInvoice collectSalesInvoice(Long invoiceId, InvoicePaymentRequest req) {
        SalesInvoice inv = siRepo.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Sales Invoice not found"));
        if (inv.getStatus() != SalesInvoice.Status.POSTED) {
            throw new BusinessRuleException("Collection can only be recorded for POSTED invoices");
        }

        BigDecimal currentPaid = inv.getPaidAmount() != null ? inv.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal remaining = inv.getTotalAmount().subtract(currentPaid);
        if (req.getAmount().compareTo(remaining) > 0) {
            throw new BusinessRuleException("Receipt amount ₹" + req.getAmount() + " exceeds pending receivable of ₹" + remaining);
        }

        // Post RECEIPT Voucher & Double-Entry GL Journal (Dr Cash/Bank, Cr 1200 Accounts Receivable)
        voucherService.createVoucher(new VoucherRequest(
                "RECEIPT",
                inv.getCustomer().getId(),
                req.getAmount(),
                req.getPaymentMode().toUpperCase()
        ));

        BigDecimal newPaid = currentPaid.add(req.getAmount());
        inv.setPaidAmount(newPaid);
        inv.setPaymentStatus(newPaid.compareTo(inv.getTotalAmount()) >= 0
                ? SalesInvoice.PaymentStatus.PAID
                : SalesInvoice.PaymentStatus.PARTIALLY_PAID);
        inv.setPaymentDate(req.getPaymentDate() != null ? req.getPaymentDate() : LocalDate.now());
        inv.setPaymentMode(req.getPaymentMode().toUpperCase());
        inv.setPaymentRef(req.getReference());

        SalesInvoice saved = siRepo.save(inv);
        auditService.log("Collected ₹" + req.getAmount() + " for Sales Invoice " + saved.getInvoiceNo() + " (" + saved.getPaymentStatus() + ")");
        return saved;
    }
}

