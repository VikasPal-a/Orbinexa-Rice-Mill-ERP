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
public class SalesServiceImpl implements SalesService {
    private final SalesOrderRepository soRepo; private final DeliveryChallanRepository dcRepo;
    private final SalesInvoiceRepository siRepo; private final SalesReturnRepository srtRepo;
    private final PartyRepository partyRepo; private final MaterialRepository materialRepo;
    private final StockLedgerRepository stockRepo; private final AccountingService accountingService;
    private final SequenceGeneratorUtil seqUtil; private final AuditService auditService;

    @Override @Transactional public SalesOrder createSalesOrder(OrderCreateRequest req) {
        Party customer = partyRepo.findById(req.getPartyId()).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        SalesOrder so = SalesOrder.builder().soNo(seqUtil.nextNumber("SO")).customer(customer).orderDate(LocalDate.now()).status(SalesOrder.Status.DRAFT).build();
        for (OrderLineRequest l : req.getLines()) {
            Material mat = materialRepo.findById(l.getMaterialId()).orElseThrow(() -> new ResourceNotFoundException("Material not found"));
            so.getLines().add(SalesOrderLine.builder().salesOrder(so).material(mat).quantity(l.getQuantity()).rate(l.getRate()).build());
        }
        SalesOrder saved = soRepo.save(so);
        auditService.log("Created " + saved.getSoNo());
        return saved;
    }
    @Override @Transactional public void approveSalesOrder(Long id) {
        SalesOrder so = soRepo.findById(id).orElseThrow();
        if (so.getStatus() != SalesOrder.Status.DRAFT) throw new BusinessRuleException("Only DRAFT order can be approved");
        so.setStatus(SalesOrder.Status.APPROVED); soRepo.save(so);
    }
    @Override @Transactional public void cancelSalesOrder(Long id) {
        SalesOrder so = soRepo.findById(id).orElseThrow();
        if (so.getStatus() != SalesOrder.Status.DRAFT && so.getStatus() != SalesOrder.Status.APPROVED) throw new BusinessRuleException("Already processed");
        so.setStatus(SalesOrder.Status.CANCELLED); soRepo.save(so);
    }
    @Override public List<SalesOrder> getAllSalesOrders() { return soRepo.findAll(); }

    @Override @Transactional public DeliveryChallan deliverSalesOrder(Long soId) {
        SalesOrder so = soRepo.findById(soId).orElseThrow();
        if (so.getStatus() != SalesOrder.Status.APPROVED) throw new BusinessRuleException("Delivery needs APPROVED order");
        String dcNo = seqUtil.nextNumber("DC");
        DeliveryChallan dc = DeliveryChallan.builder().dcNo(dcNo).salesOrder(so).deliveryDate(LocalDate.now()).status(DeliveryChallan.Status.DELIVERED).build();
        for (SalesOrderLine l : so.getLines()) {
            BigDecimal available = stockRepo.getBalanceByMaterialId(l.getMaterial().getId());
            if (available.compareTo(l.getQuantity()) < 0) throw new BusinessRuleException("Insufficient stock for " + l.getMaterial().getName());
            stockRepo.save(StockLedger.builder().material(l.getMaterial()).quantityDelta(l.getQuantity().negate()).referenceNo(dcNo).createdAt(LocalDateTime.now()).build());
            dc.getLines().add(DeliveryChallanLine.builder().deliveryChallan(dc).material(l.getMaterial()).quantity(l.getQuantity()).rate(l.getRate()).build());
        }
        so.setStatus(SalesOrder.Status.DELIVERED); soRepo.save(so);
        return dcRepo.save(dc);
    }
    @Override public List<DeliveryChallan> getAllDeliveryChallans() { return dcRepo.findAll(); }

    @Override @Transactional public SalesInvoice createSalesInvoice(Long dcId) {
        DeliveryChallan dc = dcRepo.findById(dcId).orElseThrow();
        if (dc.getStatus() != DeliveryChallan.Status.DELIVERED) throw new BusinessRuleException("Challan already invoiced");
        BigDecimal total = dc.getLines().stream().map(l -> l.getQuantity().multiply(l.getRate())).reduce(BigDecimal.ZERO, BigDecimal::add);
        Party customer = dc.getSalesOrder().getCustomer();
        SalesInvoice inv = siRepo.save(SalesInvoice.builder().invoiceNo(seqUtil.nextNumber("SI")).customer(customer).deliveryChallan(dc).invoiceDate(LocalDate.now()).totalAmount(total).status(SalesInvoice.Status.POSTED).build());
        dc.setStatus(DeliveryChallan.Status.INVOICED); dcRepo.save(dc);
        accountingService.postJournal("SI", inv.getId(), List.of(
                new AccountingService.JournalLineSpec(1200, total, BigDecimal.ZERO, "C", customer.getId()),
                new AccountingService.JournalLineSpec(4000, BigDecimal.ZERO, total, null, null)));
        return inv;
    }

    @Override @Transactional public void cancelSalesInvoice(Long invoiceId) {
        SalesInvoice inv = siRepo.findById(invoiceId).orElseThrow();
        if (inv.getStatus() != SalesInvoice.Status.POSTED) throw new BusinessRuleException("Invoice is not POSTED");
        accountingService.reverseJournal("SI", inv.getId());
        inv.setStatus(SalesInvoice.Status.CANCELLED); siRepo.save(inv);
    }
    @Override public List<SalesInvoice> getAllSalesInvoices() { return siRepo.findAll(); }

    @Override @Transactional public SalesReturn createSalesReturn(ReturnRequest req) {
        SalesInvoice inv = siRepo.findById(req.getInvoiceId()).orElseThrow();
        DeliveryChallanLine firstLine = inv.getDeliveryChallan().getLines().get(0);
        BigDecimal amount = req.getQuantity().multiply(firstLine.getRate());
        String retNo = seqUtil.nextNumber("SRT");
        stockRepo.save(StockLedger.builder().material(firstLine.getMaterial()).quantityDelta(req.getQuantity()).referenceNo(retNo).createdAt(LocalDateTime.now()).build());
        SalesReturn srt = srtRepo.save(SalesReturn.builder().returnNo(retNo).salesInvoice(inv).material(firstLine.getMaterial()).quantity(req.getQuantity()).amount(amount).returnDate(LocalDate.now()).build());
        accountingService.postJournal("SRT", srt.getId(), List.of(
                new AccountingService.JournalLineSpec(4000, amount, BigDecimal.ZERO, null, null),
                new AccountingService.JournalLineSpec(1200, BigDecimal.ZERO, amount, "C", inv.getCustomer().getId())));
        return srt;
    }
    @Override public List<SalesReturn> getAllSalesReturns() { return srtRepo.findAll(); }
}
