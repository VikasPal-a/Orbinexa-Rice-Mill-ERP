package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.ReturnRequest;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.exceptions.ResourceNotFoundException;
import com.orbinexa.erp.repository.PurchaseInvoiceRepository;
import com.orbinexa.erp.repository.PurchaseReturnRepository;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.service.PurchaseReturnService;
import com.orbinexa.erp.service.StockLedgerService;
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
public class PurchaseReturnServiceImpl implements PurchaseReturnService {

    private final PurchaseReturnRepository prtRepo;
    private final PurchaseInvoiceRepository piRepo;
    private final StockLedgerService stockLedgerService;
    private final ProcurementAccountingHandler accountingHandler;
    private final SequenceGeneratorUtil seqUtil;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseReturn> getPurchaseReturns(Long invoiceId, Long materialId) {
        return prtRepo.findFiltered(invoiceId, materialId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PurchaseReturn> getPurchaseReturnsPaged(int page, int size, String search, Long invoiceId, Long materialId) {
        return PagedResponse.of(prtRepo.findPaged(invoiceId, materialId, PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size)));
    }

    @Override
    @Transactional
    public PurchaseReturn createPurchaseReturn(ReturnRequest req) {
        PurchaseInvoice inv = piRepo.findById(req.getInvoiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
        if (inv.getStatus() != PurchaseInvoice.Status.APPROVED && inv.getStatus() != PurchaseInvoice.Status.POSTED) {
            throw new BusinessRuleException("Return can only be created against an APPROVED invoice");
        }

        GoodsReceiptLine firstLine = inv.getGoodsReceipt().getLines().get(0);
        stockLedgerService.ensureAvailableStock(
                firstLine.getMaterial().getId(),
                req.getQuantity(),
                "Not enough stock to return"
        );

        BigDecimal amount = req.getQuantity().multiply(firstLine.getRate());
        String retNo = seqUtil.nextNumber("PRT");

        stockLedgerService.recordMovement(
                firstLine.getMaterial(),
                req.getQuantity().negate(),
                retNo,
                "PURCHASE_RETURN",
                inv.getSupplier() != null ? inv.getSupplier().getName() : null,
                "Main Warehouse",
                null,
                req.getReason() != null ? req.getReason() : "Purchase Return against " + inv.getInvoiceNo()
        );

        PurchaseReturn prt = prtRepo.save(PurchaseReturn.builder()
                .returnNo(retNo)
                .purchaseInvoice(inv)
                .material(firstLine.getMaterial())
                .quantity(req.getQuantity())
                .amount(amount)
                .returnDate(LocalDate.now())
                .reason(req.getReason())
                .build());

        accountingHandler.postPurchaseReturnJournal(prt, inv.getSupplier().getId(), amount);
        auditService.log("Created purchase return " + prt.getReturnNo() + " (₹" + amount + ")");
        return prt;
    }

    @Override
    @Transactional
    public PurchaseReturn updatePurchaseReturn(Long returnId, ReturnRequest req) {
        PurchaseReturn prt = prtRepo.findById(returnId)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase Return not found"));
        PurchaseInvoice inv = prt.getPurchaseInvoice();
        GoodsReceiptLine firstLine = inv.getGoodsReceipt().getLines().get(0);

        BigDecimal oldQty = prt.getQuantity();
        BigDecimal newQty = req.getQuantity();
        BigDecimal diff = newQty.subtract(oldQty);

        if (diff.compareTo(BigDecimal.ZERO) > 0) {
            stockLedgerService.ensureAvailableStock(
                    firstLine.getMaterial().getId(),
                    diff,
                    "Not enough stock for the additional return quantity"
            );
        }

        if (diff.compareTo(BigDecimal.ZERO) != 0) {
            stockLedgerService.recordMovement(
                    firstLine.getMaterial(),
                    diff.negate(),
                    prt.getReturnNo() + "-UPD",
                    "PURCHASE_RETURN_ADJ",
                    inv.getSupplier() != null ? inv.getSupplier().getName() : null,
                    "Main Warehouse",
                    null,
                    req.getReason()
            );
        }

        accountingHandler.reversePurchaseReturnJournal(prt.getId());
        BigDecimal newAmount = newQty.multiply(firstLine.getRate());

        prt.setQuantity(newQty);
        prt.setAmount(newAmount);
        prt.setReason(req.getReason());
        PurchaseReturn saved = prtRepo.save(prt);

        accountingHandler.postPurchaseReturnJournal(saved, inv.getSupplier().getId(), newAmount);
        auditService.log("Updated purchase return " + saved.getReturnNo() + " (New Qty: " + newQty + ")");
        return saved;
    }
}

