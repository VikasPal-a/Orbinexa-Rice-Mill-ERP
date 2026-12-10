package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.GrnUpdateRequest;
import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.ReceiveGoodsRequest;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.exceptions.ResourceNotFoundException;
import com.orbinexa.erp.repository.GoodsReceiptRepository;
import com.orbinexa.erp.repository.PurchaseOrderRepository;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.service.GoodsReceiptService;
import com.orbinexa.erp.service.StockLedgerService;
import com.orbinexa.erp.service.impl.support.ProcurementLineAssembler;
import com.orbinexa.erp.service.impl.support.WeighbridgeCalculator;
import com.orbinexa.erp.util.PaginationUtil;
import com.orbinexa.erp.util.SequenceGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GoodsReceiptServiceImpl implements GoodsReceiptService {

    private final GoodsReceiptRepository grnRepo;
    private final PurchaseOrderRepository poRepo;
    private final StockLedgerService stockLedgerService;
    private final WeighbridgeCalculator weighbridgeCalculator;
    private final ProcurementLineAssembler lineAssembler;
    private final SequenceGeneratorUtil seqUtil;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public List<GoodsReceipt> getGoodsReceipts(GoodsReceipt.Status status, Long supplierId, String truckNumber) {
        String normalizedTruck = PaginationUtil.normalizeSearch(truckNumber);
        return grnRepo.findFiltered(status, supplierId, normalizedTruck);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<GoodsReceipt> getGoodsReceiptsPaged(int page, int size, String search, GoodsReceipt.Status status, Long supplierId, String truckNumber) {
        Page<Long> idPage = grnRepo.findPagedIds(status, supplierId, PaginationUtil.normalizeSearch(truckNumber), PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size));
        List<GoodsReceipt> items = idPage.isEmpty() ? Collections.emptyList() : grnRepo.findByIdInWithDetails(idPage.getContent());
        return PagedResponse.of(idPage, items);
    }

    @Override
    @Transactional
    public GoodsReceipt receiveGoods(Long poId, ReceiveGoodsRequest req) {
        PurchaseOrder po = poRepo.findById(poId)
                .orElseThrow(() -> new ResourceNotFoundException("PO not found"));
        if (po.getStatus() != PurchaseOrder.Status.APPROVED) {
            throw new BusinessRuleException("Receive only against APPROVED order");
        }

        BigDecimal gross = req != null ? req.getGrossWeight() : null;
        BigDecimal tare = req != null ? req.getTareWeight() : null;
        BigDecimal net = weighbridgeCalculator.resolveNetWeight(gross, tare, req != null ? req.getNetWeight() : null);

        GoodsReceipt grn = GoodsReceipt.builder()
                .grnNo(seqUtil.nextNumber("GRN"))
                .purchaseOrder(po)
                .receiptDate(LocalDate.now())
                .status(GoodsReceipt.Status.QC_PENDING)
                .truckNumber(req != null ? req.getTruckNumber() : null)
                .grossWeight(gross)
                .tareWeight(tare)
                .netWeight(net)
                .bagCount(req != null ? req.getBagCount() : null)
                .remarks(req != null ? req.getRemarks() : null)
                .build();

        if (req != null && req.getLines() != null && !req.getLines().isEmpty()) {
            lineAssembler.populateGrnLinesFromRequest(grn, req.getLines());
        } else {
            lineAssembler.populateGrnLinesFromOrder(grn, po, net);
        }

        po.setStatus(PurchaseOrder.Status.RECEIVED);
        poRepo.save(po);
        GoodsReceipt saved = grnRepo.save(grn);
        auditService.log("Goods receipt " + saved.getGrnNo() + " (Net Wt: " + net + " Kg)");
        return saved;
    }

    @Override
    @Transactional
    public GoodsReceipt receiveGoods(Long poId) {
        return receiveGoods(poId, null);
    }

    @Override
    @Transactional
    public GoodsReceipt updateGoodsReceipt(Long id, GrnUpdateRequest req) {
        GoodsReceipt grn = grnRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GRN not found"));
        if (grn.getStatus() != GoodsReceipt.Status.QC_PENDING) {
            throw new BusinessRuleException("Only QC_PENDING goods receipt can be edited");
        }

        BigDecimal net = weighbridgeCalculator.resolveNetWeight(req.getGrossWeight(), req.getTareWeight(), req.getNetWeight());

        grn.setGrossWeight(req.getGrossWeight());
        grn.setTareWeight(req.getTareWeight());
        grn.setNetWeight(net);
        grn.setTruckNumber(req.getTruckNumber());
        grn.setBagCount(req.getBagCount());
        grn.setRemarks(req.getRemarks());

        lineAssembler.populateGrnLinesFromRequest(grn, req.getLines());

        GoodsReceipt saved = grnRepo.save(grn);
        auditService.log("Updated GRN " + saved.getGrnNo());
        return saved;
    }

    @Override
    @Transactional
    public void deleteGoodsReceipt(Long id) {
        GoodsReceipt grn = grnRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GRN not found"));
        if (grn.getStatus() != GoodsReceipt.Status.QC_PENDING && grn.getStatus() != GoodsReceipt.Status.REJECTED) {
            throw new BusinessRuleException("Only QC_PENDING or REJECTED goods receipt can be deleted");
        }
        PurchaseOrder po = grn.getPurchaseOrder();
        if (po != null && po.getStatus() == PurchaseOrder.Status.RECEIVED) {
            po.setStatus(PurchaseOrder.Status.APPROVED);
            poRepo.save(po);
        }
        grnRepo.delete(grn);
        auditService.log("Deleted GRN " + grn.getGrnNo());
    }

    @Override
    @Transactional
    public void performQualityCheck(Long grnId, boolean accepted) {
        GoodsReceipt grn = grnRepo.findById(grnId)
                .orElseThrow(() -> new ResourceNotFoundException("GRN not found"));
        if (grn.getStatus() != GoodsReceipt.Status.QC_PENDING) {
            throw new BusinessRuleException("Quality check already done");
        }
        if (accepted) {
            String supplierName = grn.getPurchaseOrder() != null && grn.getPurchaseOrder().getSupplier() != null
                    ? grn.getPurchaseOrder().getSupplier().getName() : null;
            String remarks = grn.getRemarks() != null ? grn.getRemarks() : "P2P Weighbridge Receipt QC Accepted";
            for (GoodsReceiptLine l : grn.getLines()) {
                stockLedgerService.recordMovement(
                        l.getMaterial(),
                        l.getQuantity(),
                        grn.getGrnNo(),
                        "GRN_IN",
                        supplierName,
                        "Main Warehouse",
                        grn.getTruckNumber(),
                        remarks
                );
            }
            grn.setStatus(GoodsReceipt.Status.ACCEPTED);
        } else {
            grn.setStatus(GoodsReceipt.Status.REJECTED);
        }
        grnRepo.save(grn);
        auditService.log((accepted ? "QC accepted " : "QC rejected ") + grn.getGrnNo());
    }
}

