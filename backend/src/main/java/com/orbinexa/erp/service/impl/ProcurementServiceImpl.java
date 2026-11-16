package com.orbinexa.erp.service.impl;
import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.exceptions.*;
import com.orbinexa.erp.repository.*;
import com.orbinexa.erp.service.*;
import com.orbinexa.erp.util.SequenceGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

@Service @RequiredArgsConstructor
public class ProcurementServiceImpl implements ProcurementService {
    private final PurchaseRequisitionRepository prRepo; private final PurchaseOrderRepository poRepo;
    private final GoodsReceiptRepository grnRepo; private final PurchaseInvoiceRepository piRepo;
    private final PurchaseReturnRepository prtRepo; private final PartyRepository partyRepo;
    private final MaterialRepository materialRepo; private final StockLedgerRepository stockRepo;
    private final AccountingService accountingService; private final SequenceGeneratorUtil seqUtil; private final AuditService auditService;

    @Override @Transactional public PurchaseRequisition createRequisition(RequisitionRequest req) {
        Material mat = materialRepo.findById(req.getMaterialId()).orElseThrow(() -> new ResourceNotFoundException("Material not found"));
        return prRepo.save(PurchaseRequisition.builder().reqNo(seqUtil.nextNumber("PR")).reqDate(LocalDate.now()).material(mat).quantity(req.getQuantity()).note(req.getNote()).status(PurchaseRequisition.Status.DRAFT).build());
    }
    @Override @Transactional public void approveRequisition(Long id) {
        PurchaseRequisition pr = prRepo.findById(id).orElseThrow();
        if (pr.getStatus() != PurchaseRequisition.Status.DRAFT) throw new BusinessRuleException("Only DRAFT requisition can be approved");
        pr.setStatus(PurchaseRequisition.Status.APPROVED); prRepo.save(pr);
    }
    @Override @Transactional public void cancelRequisition(Long id) {
        PurchaseRequisition pr = prRepo.findById(id).orElseThrow();
        if (pr.getStatus() != PurchaseRequisition.Status.DRAFT && pr.getStatus() != PurchaseRequisition.Status.APPROVED) throw new BusinessRuleException("Cannot cancel");
        pr.setStatus(PurchaseRequisition.Status.CANCELLED); prRepo.save(pr);
    }
    @Override @Transactional public PurchaseOrder convertRequisitionToPo(Long id, ConvertReqRequest req) {
        PurchaseRequisition pr = prRepo.findById(id).orElseThrow();
        if (pr.getStatus() != PurchaseRequisition.Status.APPROVED) throw new BusinessRuleException("Only APPROVED requisition can become PO");
        OrderLineRequest line = new OrderLineRequest(); line.setMaterialId(pr.getMaterial().getId()); line.setQuantity(pr.getQuantity()); line.setRate(req.getRate());
        OrderCreateRequest poReq = new OrderCreateRequest(); poReq.setPartyId(req.getSupplierId()); poReq.setLines(List.of(line));
        PurchaseOrder po = createPurchaseOrder(poReq);
        pr.setStatus(PurchaseRequisition.Status.CONVERTED); prRepo.save(pr);
        return po;
    }
    @Override public List<PurchaseRequisition> getAllRequisitions() { return prRepo.findAll(); }

    @Override @Transactional public PurchaseOrder createPurchaseOrder(OrderCreateRequest req) {
        Party supplier = partyRepo.findById(req.getPartyId()).orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        PurchaseOrder po = PurchaseOrder.builder().poNo(seqUtil.nextNumber("PO")).supplier(supplier).orderDate(LocalDate.now()).status(PurchaseOrder.Status.DRAFT).build();
        for (OrderLineRequest l : req.getLines()) {
            Material mat = materialRepo.findById(l.getMaterialId()).orElseThrow(() -> new ResourceNotFoundException("Material not found"));
            po.getLines().add(PurchaseOrderLine.builder().purchaseOrder(po).material(mat).quantity(l.getQuantity()).rate(l.getRate()).build());
        }
        PurchaseOrder saved = poRepo.save(po);
        auditService.log("Created " + saved.getPoNo());
        return saved;
    }
    @Override @Transactional public void approvePurchaseOrder(Long id) {
        PurchaseOrder po = poRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("PO not found"));
        if (po.getStatus() != PurchaseOrder.Status.DRAFT) throw new BusinessRuleException("Only DRAFT order can be approved");
        po.setStatus(PurchaseOrder.Status.APPROVED); poRepo.save(po);
        auditService.log("Approved " + po.getPoNo());
    }
    @Override @Transactional public void cancelPurchaseOrder(Long id) {
        PurchaseOrder po = poRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("PO not found"));
        if (po.getStatus() != PurchaseOrder.Status.DRAFT && po.getStatus() != PurchaseOrder.Status.APPROVED) throw new BusinessRuleException("Already processed");
        po.setStatus(PurchaseOrder.Status.CANCELLED); poRepo.save(po);
    }
    @Override public List<PurchaseOrder> getAllPurchaseOrders() { return poRepo.findAll(); }

    @Override @Transactional public GoodsReceipt receiveGoods(Long poId) {
        PurchaseOrder po = poRepo.findById(poId).orElseThrow(() -> new ResourceNotFoundException("PO not found"));
        if (po.getStatus() != PurchaseOrder.Status.APPROVED) throw new BusinessRuleException("Receive only against APPROVED order");
        GoodsReceipt grn = GoodsReceipt.builder().grnNo(seqUtil.nextNumber("GRN")).purchaseOrder(po).receiptDate(LocalDate.now()).status(GoodsReceipt.Status.QC_PENDING).build();
        for (PurchaseOrderLine l : po.getLines()) {
            grn.getLines().add(GoodsReceiptLine.builder().goodsReceipt(grn).material(l.getMaterial()).quantity(l.getQuantity()).rate(l.getRate()).build());
        }
        po.setStatus(PurchaseOrder.Status.RECEIVED); poRepo.save(po);
        GoodsReceipt saved = grnRepo.save(grn);
        auditService.log("Goods receipt " + saved.getGrnNo());
        return saved;
    }

    @Override @Transactional public void performQualityCheck(Long grnId, boolean accepted) {
        GoodsReceipt grn = grnRepo.findById(grnId).orElseThrow(() -> new ResourceNotFoundException("GRN not found"));
        if (grn.getStatus() != GoodsReceipt.Status.QC_PENDING) throw new BusinessRuleException("Quality check already done");
        if (accepted) {
            for (GoodsReceiptLine l : grn.getLines()) {
                stockRepo.save(StockLedger.builder().material(l.getMaterial()).quantityDelta(l.getQuantity()).referenceNo(grn.getGrnNo()).createdAt(LocalDateTime.now()).build());
            }
            grn.setStatus(GoodsReceipt.Status.ACCEPTED);
        } else {
            grn.setStatus(GoodsReceipt.Status.REJECTED);
        }
        grnRepo.save(grn);
        auditService.log((accepted ? "QC accepted " : "QC rejected ") + grn.getGrnNo());
    }
    @Override public List<GoodsReceipt> getAllGoodsReceipts() { return grnRepo.findAll(); }

    @Override @Transactional public PurchaseInvoice createPurchaseInvoice(Long grnId) {
        GoodsReceipt grn = grnRepo.findById(grnId).orElseThrow(() -> new ResourceNotFoundException("GRN not found"));
        if (grn.getStatus() != GoodsReceipt.Status.ACCEPTED) throw new BusinessRuleException("Invoice needs an ACCEPTED receipt");
        BigDecimal total = grn.getLines().stream().map(l -> l.getQuantity().multiply(l.getRate())).reduce(BigDecimal.ZERO, BigDecimal::add);
        Party supplier = grn.getPurchaseOrder().getSupplier();
        PurchaseInvoice inv = piRepo.save(PurchaseInvoice.builder().invoiceNo(seqUtil.nextNumber("PI")).supplier(supplier).goodsReceipt(grn).invoiceDate(LocalDate.now()).totalAmount(total).status(PurchaseInvoice.Status.POSTED).build());
        grn.setStatus(GoodsReceipt.Status.INVOICED); grnRepo.save(grn);
        accountingService.postJournal("PI", inv.getId(), List.of(
                new AccountingService.JournalLineSpec(1300, total, BigDecimal.ZERO, null, null),
                new AccountingService.JournalLineSpec(2000, BigDecimal.ZERO, total, "S", supplier.getId())));
        auditService.log("Purchase invoice " + inv.getInvoiceNo());
        return inv;
    }

    @Override @Transactional public void cancelPurchaseInvoice(Long invoiceId) {
        PurchaseInvoice inv = piRepo.findById(invoiceId).orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
        if (inv.getStatus() != PurchaseInvoice.Status.POSTED) throw new BusinessRuleException("Invoice is not POSTED");
        accountingService.reverseJournal("PI", inv.getId());
        inv.setStatus(PurchaseInvoice.Status.CANCELLED); piRepo.save(inv);
    }
    @Override public List<PurchaseInvoice> getAllPurchaseInvoices() { return piRepo.findAll(); }

    @Override @Transactional public PurchaseReturn createPurchaseReturn(ReturnRequest req) {
        PurchaseInvoice inv = piRepo.findById(req.getInvoiceId()).orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
        GoodsReceiptLine firstLine = inv.getGoodsReceipt().getLines().get(0);
        BigDecimal currentStock = stockRepo.getBalanceByMaterialId(firstLine.getMaterial().getId());
        if (currentStock.compareTo(req.getQuantity()) < 0) throw new BusinessRuleException("Not enough stock to return");
        BigDecimal amount = req.getQuantity().multiply(firstLine.getRate());
        String retNo = seqUtil.nextNumber("PRT");
        stockRepo.save(StockLedger.builder().material(firstLine.getMaterial()).quantityDelta(req.getQuantity().negate()).referenceNo(retNo).createdAt(LocalDateTime.now()).build());
        PurchaseReturn prt = prtRepo.save(PurchaseReturn.builder().returnNo(retNo).purchaseInvoice(inv).material(firstLine.getMaterial()).quantity(req.getQuantity()).amount(amount).returnDate(LocalDate.now()).build());
        accountingService.postJournal("PRT", prt.getId(), List.of(
                new AccountingService.JournalLineSpec(2000, amount, BigDecimal.ZERO, "S", inv.getSupplier().getId()),
                new AccountingService.JournalLineSpec(1300, BigDecimal.ZERO, amount, null, null)));
        return prt;
    }
    @Override public List<PurchaseReturn> getAllPurchaseReturns() { return prtRepo.findAll(); }
}
