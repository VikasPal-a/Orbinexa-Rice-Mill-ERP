package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.SalesInvoiceCreateRequest;
import com.orbinexa.erp.entity.DeliveryChallan;
import com.orbinexa.erp.entity.Party;
import com.orbinexa.erp.entity.SalesInvoice;
import com.orbinexa.erp.entity.SalesOrder;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.exceptions.ResourceNotFoundException;
import com.orbinexa.erp.repository.DeliveryChallanRepository;
import com.orbinexa.erp.repository.SalesInvoiceRepository;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.service.SalesInvoiceService;
import com.orbinexa.erp.service.impl.support.GstCalculator;
import com.orbinexa.erp.service.impl.support.SalesAccountingHandler;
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
public class SalesInvoiceServiceImpl implements SalesInvoiceService {

    private final SalesInvoiceRepository siRepo;
    private final DeliveryChallanRepository dcRepo;
    private final GstCalculator gstCalculator;
    private final SalesAccountingHandler accountingHandler;
    private final SequenceGeneratorUtil seqUtil;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public List<SalesInvoice> getSalesInvoices(SalesInvoice.Status status, SalesInvoice.PaymentStatus paymentStatus, Long customerId) {
        return siRepo.findFiltered(status, paymentStatus, customerId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<SalesInvoice> getSalesInvoicesPaged(int page, int size, String search, SalesInvoice.Status status, SalesInvoice.PaymentStatus paymentStatus, Long customerId) {
        return PagedResponse.of(siRepo.findPaged(status, paymentStatus, customerId, PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size)));
    }

    @Override
    @Transactional
    public SalesInvoice createSalesInvoice(Long dcId, SalesInvoiceCreateRequest req) {
        DeliveryChallan dc = dcRepo.findById(dcId)
                .orElseThrow(() -> new ResourceNotFoundException("Challan not found"));
        if (dc.getStatus() != DeliveryChallan.Status.DELIVERED) {
            throw new BusinessRuleException("Challan already invoiced");
        }

        SalesOrder so = dc.getSalesOrder();
        Party customer = so.getCustomer();
        String placeOfSupply = (so.getPlaceOfSupply() != null && !so.getPlaceOfSupply().isBlank())
                ? so.getPlaceOfSupply()
                : customer.getState();

        BigDecimal freight = req != null ? req.getFreightCharges() : BigDecimal.ZERO;
        GstCalculator.GstBreakdown tax = gstCalculator.computeInvoiceTotals(dc.getLines(), placeOfSupply, freight);

        LocalDate invDate = LocalDate.now();
        LocalDate dueDate = (req != null && req.getDueDate() != null) ? req.getDueDate() : invDate.plusDays(15);

        SalesInvoice inv = siRepo.save(SalesInvoice.builder()
                .invoiceNo(seqUtil.nextNumber("SI"))
                .customer(customer)
                .deliveryChallan(dc)
                .invoiceDate(invDate)
                .dueDate(dueDate)
                .customerGstin(customer.getGstNumber())
                .placeOfSupply(placeOfSupply)
                .supplyType(tax.supplyType())
                .ewayBillNo(dc.getEwayBillNo())
                .vehicleNumber(dc.getVehicleNumber())
                .taxableAmount(tax.taxableAmount())
                .discountAmount(tax.discountAmount())
                .cgstAmount(tax.cgstAmount())
                .sgstAmount(tax.sgstAmount())
                .igstAmount(tax.igstAmount())
                .totalGstAmount(tax.totalGstAmount())
                .freightCharges(tax.freightCharges())
                .roundOff(tax.roundOff())
                .totalAmount(tax.grandTotal())
                .paidAmount(BigDecimal.ZERO)
                .paymentStatus(SalesInvoice.PaymentStatus.UNPAID)
                .status(SalesInvoice.Status.POSTED)
                .build());

        dc.setStatus(DeliveryChallan.Status.INVOICED);
        dcRepo.save(dc);

        accountingHandler.postSalesInvoiceJournal(inv, tax);
        auditService.log("Posted GST Sales Invoice " + inv.getInvoiceNo() + " (₹" + tax.grandTotal() + ")");
        return inv;
    }

    @Override
    @Transactional
    public SalesInvoice createSalesInvoice(Long dcId) {
        return createSalesInvoice(dcId, null);
    }

    @Override
    @Transactional
    public void cancelSalesInvoice(Long invoiceId) {
        SalesInvoice inv = siRepo.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Sales invoice not found"));
        if (inv.getStatus() != SalesInvoice.Status.POSTED) {
            throw new BusinessRuleException("Invoice is not POSTED");
        }
        if (inv.getPaidAmount() != null && inv.getPaidAmount().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessRuleException("Cannot cancel invoice with collected payments");
        }
        accountingHandler.reverseSalesInvoiceJournal(inv.getId());
        inv.setStatus(SalesInvoice.Status.CANCELLED);
        siRepo.save(inv);
        auditService.log("Cancelled Sales Invoice " + inv.getInvoiceNo());
    }
}

