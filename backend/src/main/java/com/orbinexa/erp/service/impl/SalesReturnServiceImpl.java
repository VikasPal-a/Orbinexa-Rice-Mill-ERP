package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.ReturnRequest;
import com.orbinexa.erp.entity.DeliveryChallanLine;
import com.orbinexa.erp.entity.SalesInvoice;
import com.orbinexa.erp.entity.SalesReturn;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.exceptions.ResourceNotFoundException;
import com.orbinexa.erp.repository.SalesInvoiceRepository;
import com.orbinexa.erp.repository.SalesReturnRepository;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.service.SalesReturnService;
import com.orbinexa.erp.service.StockLedgerService;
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
public class SalesReturnServiceImpl implements SalesReturnService {

    private final SalesReturnRepository srtRepo;
    private final SalesInvoiceRepository siRepo;
    private final StockLedgerService stockLedgerService;
    private final SalesAccountingHandler accountingHandler;
    private final SequenceGeneratorUtil seqUtil;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public List<SalesReturn> getAllSalesReturns() {
        return srtRepo.findAllOrdered();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<SalesReturn> getSalesReturnsPaged(int page, int size, String search) {
        return PagedResponse.of(srtRepo.findPaged(PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size)));
    }

    @Override
    @Transactional
    public SalesReturn createSalesReturn(ReturnRequest req) {
        SalesInvoice inv = siRepo.findById(req.getInvoiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Sales invoice not found"));
        if (inv.getStatus() != SalesInvoice.Status.POSTED) {
            throw new BusinessRuleException("Sales Return can only be created against a POSTED invoice");
        }
        DeliveryChallanLine firstLine = requireFirstChallanLine(inv);
        validateReturnQuantity(req.getQuantity(), firstLine.getQuantity());

        BigDecimal amount = req.getQuantity().multiply(firstLine.getRate());
        String retNo = seqUtil.nextNumber("SRT");

        stockLedgerService.recordMovement(
                firstLine.getMaterial(),
                req.getQuantity(),
                retNo,
                "SALES_RETURN",
                inv.getCustomer() != null ? inv.getCustomer().getName() : null,
                "Main Warehouse",
                null,
                req.getReason() != null ? req.getReason() : "Sales Return against " + inv.getInvoiceNo()
        );

        SalesReturn srt = srtRepo.save(SalesReturn.builder()
                .returnNo(retNo)
                .salesInvoice(inv)
                .material(firstLine.getMaterial())
                .quantity(req.getQuantity())
                .amount(amount)
                .returnDate(LocalDate.now())
                .reason(req.getReason())
                .build());

        accountingHandler.postSalesReturnJournal(srt, inv.getCustomer().getId(), amount);
        auditService.log("Created Sales Return " + srt.getReturnNo());
        return srt;
    }

    @Override
    @Transactional
    public SalesReturn updateSalesReturn(Long returnId, ReturnRequest req) {
        SalesReturn srt = srtRepo.findById(returnId)
                .orElseThrow(() -> new ResourceNotFoundException("Sales Return not found"));
        SalesInvoice inv = srt.getSalesInvoice();
        DeliveryChallanLine firstLine = requireFirstChallanLine(inv);

        if (req.getQuantity().compareTo(firstLine.getQuantity()) > 0) {
            throw new BusinessRuleException("Return quantity exceeds invoiced quantity (" + firstLine.getQuantity() + ")");
        }

        BigDecimal diff = req.getQuantity().subtract(srt.getQuantity());
        if (diff.compareTo(BigDecimal.ZERO) != 0) {
            stockLedgerService.recordMovement(
                    firstLine.getMaterial(),
                    diff,
                    srt.getReturnNo() + "-UPD",
                    "SALES_RETURN",
                    inv.getCustomer() != null ? inv.getCustomer().getName() : null,
                    "Main Warehouse",
                    null,
                    req.getReason() != null ? req.getReason() : "Updated Sales Return"
            );
        }

        accountingHandler.reverseSalesReturnJournal(srt.getId());
        BigDecimal newAmount = req.getQuantity().multiply(firstLine.getRate());

        srt.setQuantity(req.getQuantity());
        srt.setAmount(newAmount);
        srt.setReason(req.getReason());
        SalesReturn saved = srtRepo.save(srt);

        accountingHandler.postSalesReturnJournal(saved, inv.getCustomer().getId(), newAmount);
        auditService.log("Updated Sales Return " + saved.getReturnNo());
        return saved;
    }

    private DeliveryChallanLine requireFirstChallanLine(SalesInvoice inv) {
        List<DeliveryChallanLine> lines = inv.getDeliveryChallan() != null ? inv.getDeliveryChallan().getLines() : null;
        if (lines == null || lines.isEmpty()) {
            throw new BusinessRuleException("No delivery items found on this invoice");
        }
        return lines.get(0);
    }

    private void validateReturnQuantity(BigDecimal returnQty, BigDecimal invoicedQty) {
        if (returnQty.compareTo(invoicedQty) > 0) {
            throw new BusinessRuleException("Return quantity (" + returnQty + ") exceeds invoiced quantity (" + invoicedQty + ")");
        }
    }
}

