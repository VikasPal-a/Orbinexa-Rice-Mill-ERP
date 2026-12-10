package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.InvoicePaymentRequest;
import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.SupplierPaymentSummary;
import com.orbinexa.erp.dto.ErpDtos.VoucherRequest;
import com.orbinexa.erp.entity.GoodsReceipt;
import com.orbinexa.erp.entity.Party;
import com.orbinexa.erp.entity.PurchaseInvoice;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.exceptions.ResourceNotFoundException;
import com.orbinexa.erp.repository.GoodsReceiptRepository;
import com.orbinexa.erp.repository.PurchaseInvoiceRepository;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.service.PurchaseInvoiceService;
import com.orbinexa.erp.service.VoucherService;
import com.orbinexa.erp.service.impl.support.ProcurementAccountingHandler;
import com.orbinexa.erp.util.PaginationUtil;
import com.orbinexa.erp.util.SequenceGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseInvoiceServiceImpl implements PurchaseInvoiceService {

    private static final List<PurchaseInvoice.Status> ACTIVE_FINANCIAL_STATUSES =
            List.of(PurchaseInvoice.Status.APPROVED, PurchaseInvoice.Status.POSTED);
    private static final List<PurchaseInvoice.Status> NON_CANCELLED_STATUSES =
            List.of(PurchaseInvoice.Status.PENDING_APPROVAL, PurchaseInvoice.Status.APPROVED, PurchaseInvoice.Status.POSTED);

    private final PurchaseInvoiceRepository piRepo;
    private final GoodsReceiptRepository grnRepo;
    private final VoucherService voucherService;
    private final ProcurementAccountingHandler accountingHandler;
    private final SequenceGeneratorUtil seqUtil;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseInvoice> getPurchaseInvoices(
            PurchaseInvoice.Status status,
            PurchaseInvoice.PaymentStatus paymentStatus,
            Long supplierId) {
        return piRepo.findFiltered(status, paymentStatus, supplierId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PurchaseInvoice> getPurchaseInvoicesPaged(
            int page,
            int size,
            String search,
            PurchaseInvoice.Status status,
            PurchaseInvoice.PaymentStatus paymentStatus,
            Long supplierId,
            boolean cancelledOnly) {
        List<PurchaseInvoice.Status> statuses;
        if (cancelledOnly) {
            statuses = List.of(PurchaseInvoice.Status.CANCELLED);
        } else if (status != null) {
            statuses = List.of(status);
        } else {
            statuses = NON_CANCELLED_STATUSES;
        }
        return PagedResponse.of(piRepo.findPaged(statuses, paymentStatus, supplierId, PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseInvoice> getCancelledInvoices() {
        return piRepo.findFiltered(PurchaseInvoice.Status.CANCELLED, null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseInvoice> getPendingPaymentInvoices() {
        return piRepo.findPendingPaymentInvoices(ACTIVE_FINANCIAL_STATUSES);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplierPaymentSummary> getSupplierPaymentSummary() {
        return piRepo.getSupplierPaymentSummaryRows(ACTIVE_FINANCIAL_STATUSES).stream()
                .map(row -> new SupplierPaymentSummary(
                        (Long) row[0],
                        (String) row[1],
                        (Long) row[2],
                        (BigDecimal) row[3],
                        (BigDecimal) row[4],
                        (BigDecimal) row[5]
                ))
                .toList();
    }

    @Override
    @Transactional
    public PurchaseInvoice createPurchaseInvoice(Long grnId) {
        GoodsReceipt grn = grnRepo.findById(grnId)
                .orElseThrow(() -> new ResourceNotFoundException("GRN not found"));
        if (grn.getStatus() != GoodsReceipt.Status.ACCEPTED) {
            throw new BusinessRuleException("Invoice needs an ACCEPTED receipt");
        }
        BigDecimal total = grn.getLines().stream()
                .map(l -> l.getQuantity().multiply(l.getRate()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Party supplier = grn.getPurchaseOrder().getSupplier();

        PurchaseInvoice inv = piRepo.save(PurchaseInvoice.builder()
                .invoiceNo(seqUtil.nextNumber("PI"))
                .supplier(supplier)
                .goodsReceipt(grn)
                .invoiceDate(LocalDate.now())
                .totalAmount(total)
                .paidAmount(BigDecimal.ZERO)
                .paymentStatus(PurchaseInvoice.PaymentStatus.UNPAID)
                .status(PurchaseInvoice.Status.PENDING_APPROVAL)
                .build());

        grn.setStatus(GoodsReceipt.Status.INVOICED);
        grnRepo.save(grn);

        auditService.log("Created Purchase Invoice " + inv.getInvoiceNo() + " (Pending Admin Approval)");
        return inv;
    }

    @Override
    @Transactional
    public PurchaseInvoice approvePurchaseInvoice(Long invoiceId) {
        PurchaseInvoice inv = piRepo.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
        if (inv.getStatus() != PurchaseInvoice.Status.PENDING_APPROVAL) {
            throw new BusinessRuleException("Only PENDING_APPROVAL invoice can be approved");
        }

        inv.setStatus(PurchaseInvoice.Status.APPROVED);
        PurchaseInvoice saved = piRepo.save(inv);

        accountingHandler.postPurchaseInvoiceJournal(saved);
        auditService.log("Admin approved purchase invoice " + saved.getInvoiceNo() + " - Posted to GL");
        return saved;
    }

    @Override
    @Transactional
    public PurchaseInvoice recordInvoicePayment(Long invoiceId, InvoicePaymentRequest req) {
        PurchaseInvoice inv = piRepo.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
        if (inv.getStatus() != PurchaseInvoice.Status.APPROVED && inv.getStatus() != PurchaseInvoice.Status.POSTED) {
            throw new BusinessRuleException("Payment can only be recorded for APPROVED invoices");
        }

        BigDecimal currentPaid = inv.getPaidAmount() != null ? inv.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal remaining = inv.getTotalAmount().subtract(currentPaid);
        if (req.getAmount().compareTo(remaining) > 0) {
            throw new BusinessRuleException("Payment amount ₹" + req.getAmount() + " exceeds pending balance of ₹" + remaining);
        }

        voucherService.createVoucher(new VoucherRequest(
                "PAYMENT",
                inv.getSupplier().getId(),
                req.getAmount(),
                req.getPaymentMode().toUpperCase()
        ));

        BigDecimal newPaid = currentPaid.add(req.getAmount());
        inv.setPaidAmount(newPaid);
        inv.setPaymentStatus(newPaid.compareTo(inv.getTotalAmount()) >= 0
                ? PurchaseInvoice.PaymentStatus.PAID
                : PurchaseInvoice.PaymentStatus.PARTIALLY_PAID);
        inv.setPaymentDate(req.getPaymentDate() != null ? req.getPaymentDate() : LocalDate.now());
        inv.setPaymentMode(req.getPaymentMode().toUpperCase());
        inv.setPaymentRef(req.getReference());

        PurchaseInvoice saved = piRepo.save(inv);
        auditService.log("Recorded payment ₹" + req.getAmount() + " for Invoice " + saved.getInvoiceNo() + " (" + saved.getPaymentStatus() + ")");
        return saved;
    }

    @Override
    @Transactional
    public void cancelPurchaseInvoice(Long invoiceId) {
        PurchaseInvoice inv = piRepo.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
        if (inv.getStatus() == PurchaseInvoice.Status.CANCELLED) {
            throw new BusinessRuleException("Invoice is already CANCELLED");
        }
        if (inv.getPaidAmount() != null && inv.getPaidAmount().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessRuleException("Cannot cancel an invoice with recorded payments. Reverse payments first.");
        }

        if (inv.getStatus() == PurchaseInvoice.Status.APPROVED || inv.getStatus() == PurchaseInvoice.Status.POSTED) {
            accountingHandler.reversePurchaseInvoiceJournal(inv.getId());
        }

        inv.setStatus(PurchaseInvoice.Status.CANCELLED);
        piRepo.save(inv);
        auditService.log("Cancelled invoice " + inv.getInvoiceNo());
    }
}

