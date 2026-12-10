package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.OrderCreateRequest;
import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.Party;
import com.orbinexa.erp.entity.PurchaseOrder;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.exceptions.ResourceNotFoundException;
import com.orbinexa.erp.repository.GoodsReceiptRepository;
import com.orbinexa.erp.repository.PartyRepository;
import com.orbinexa.erp.repository.PurchaseOrderRepository;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.service.PurchaseOrderService;
import com.orbinexa.erp.service.impl.support.ProcurementLineAssembler;
import com.orbinexa.erp.util.PaginationUtil;
import com.orbinexa.erp.util.SequenceGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderRepository poRepo;
    private final GoodsReceiptRepository grnRepo;
    private final PartyRepository partyRepo;
    private final ProcurementLineAssembler lineAssembler;
    private final SequenceGeneratorUtil seqUtil;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseOrder> getPurchaseOrders(PurchaseOrder.Status status, Long supplierId) {
        return poRepo.findFiltered(status, supplierId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PurchaseOrder> getPurchaseOrdersPaged(int page, int size, String search, PurchaseOrder.Status status, Long supplierId) {
        Page<Long> idPage = poRepo.findPagedIds(status, supplierId, PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size));
        List<PurchaseOrder> items = idPage.isEmpty() ? Collections.emptyList() : poRepo.findByIdInWithDetails(idPage.getContent());
        return PagedResponse.of(idPage, items);
    }

    @Override
    @Transactional
    public PurchaseOrder createPurchaseOrder(OrderCreateRequest req) {
        Party supplier = partyRepo.findById(req.getPartyId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        PurchaseOrder po = PurchaseOrder.builder()
                .poNo(seqUtil.nextNumber("PO"))
                .supplier(supplier)
                .orderDate(LocalDate.now())
                .status(PurchaseOrder.Status.DRAFT)
                .build();
        lineAssembler.populateOrderLines(po, req.getLines());
        PurchaseOrder saved = poRepo.save(po);
        auditService.log("Created " + saved.getPoNo());
        return saved;
    }

    @Override
    @Transactional
    public PurchaseOrder updatePurchaseOrder(Long id, OrderCreateRequest req) {
        PurchaseOrder po = poRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PO not found"));
        if (po.getStatus() != PurchaseOrder.Status.DRAFT) {
            throw new BusinessRuleException("Only DRAFT purchase order can be edited");
        }
        Party supplier = partyRepo.findById(req.getPartyId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        po.setSupplier(supplier);
        lineAssembler.populateOrderLines(po, req.getLines());
        PurchaseOrder saved = poRepo.save(po);
        auditService.log("Updated PO " + saved.getPoNo());
        return saved;
    }

    @Override
    @Transactional
    public void deletePurchaseOrder(Long id) {
        PurchaseOrder po = poRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PO not found"));
        if (po.getStatus() != PurchaseOrder.Status.DRAFT && po.getStatus() != PurchaseOrder.Status.CANCELLED) {
            throw new BusinessRuleException("Only DRAFT or CANCELLED purchase order can be deleted");
        }
        // Uses indexed fk_grn_po / idx_grn_po lookup instead of loading full table
        if (grnRepo.existsByPurchaseOrderId(id)) {
            throw new BusinessRuleException("Cannot delete purchase order with linked goods receipts");
        }
        poRepo.delete(po);
        auditService.log("Deleted PO " + po.getPoNo());
    }

    @Override
    @Transactional
    public void approvePurchaseOrder(Long id) {
        PurchaseOrder po = poRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PO not found"));
        if (po.getStatus() != PurchaseOrder.Status.DRAFT) {
            throw new BusinessRuleException("Only DRAFT order can be approved");
        }
        po.setStatus(PurchaseOrder.Status.APPROVED);
        poRepo.save(po);
        auditService.log("Approved " + po.getPoNo());
    }

    @Override
    @Transactional
    public void cancelPurchaseOrder(Long id) {
        PurchaseOrder po = poRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PO not found"));
        if (po.getStatus() != PurchaseOrder.Status.DRAFT && po.getStatus() != PurchaseOrder.Status.APPROVED) {
            throw new BusinessRuleException("Already processed");
        }
        po.setStatus(PurchaseOrder.Status.CANCELLED);
        poRepo.save(po);
        auditService.log("Cancelled " + po.getPoNo());
    }
}

