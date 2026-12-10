package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.exceptions.*;
import com.orbinexa.erp.repository.*;
import com.orbinexa.erp.service.*;
import com.orbinexa.erp.util.PaginationUtil;
import com.orbinexa.erp.util.SequenceGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseRequisitionServiceImpl implements PurchaseRequisitionService {

    private final PurchaseRequisitionRepository prRepo;
    private final MaterialRepository materialRepo;
    private final PurchaseOrderService purchaseOrderService;
    private final SequenceGeneratorUtil seqUtil;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseRequisition> getRequisitions(PurchaseRequisition.Status status, Long materialId) {
        return prRepo.findFiltered(status, materialId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PurchaseRequisition> getRequisitionsPaged(int page, int size, String search, PurchaseRequisition.Status status, Long materialId) {
        return PagedResponse.of(prRepo.findPaged(status, materialId, PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size)));
    }

    @Override
    @Transactional
    public PurchaseRequisition createRequisition(RequisitionRequest req) {
        Material mat = materialRepo.findById(req.getMaterialId())
                .orElseThrow(() -> new ResourceNotFoundException("Material not found"));
        PurchaseRequisition pr = prRepo.save(PurchaseRequisition.builder()
                .reqNo(seqUtil.nextNumber("PR"))
                .reqDate(LocalDate.now())
                .material(mat)
                .quantity(req.getQuantity())
                .note(req.getNote())
                .status(PurchaseRequisition.Status.DRAFT)
                .build());
        auditService.log("Created requisition " + pr.getReqNo());
        return pr;
    }

    @Override
    @Transactional
    public PurchaseRequisition updateRequisition(Long id, RequisitionRequest req) {
        PurchaseRequisition pr = prRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Requisition not found"));
        if (pr.getStatus() != PurchaseRequisition.Status.DRAFT) {
            throw new BusinessRuleException("Only DRAFT requisition can be edited");
        }
        Material mat = materialRepo.findById(req.getMaterialId())
                .orElseThrow(() -> new ResourceNotFoundException("Material not found"));
        pr.setMaterial(mat);
        pr.setQuantity(req.getQuantity());
        pr.setNote(req.getNote());
        PurchaseRequisition saved = prRepo.save(pr);
        auditService.log("Updated requisition " + saved.getReqNo());
        return saved;
    }

    @Override
    @Transactional
    public void deleteRequisition(Long id) {
        PurchaseRequisition pr = prRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Requisition not found"));
        if (pr.getStatus() != PurchaseRequisition.Status.DRAFT && pr.getStatus() != PurchaseRequisition.Status.CANCELLED) {
            throw new BusinessRuleException("Only DRAFT or CANCELLED requisition can be deleted");
        }
        prRepo.delete(pr);
        auditService.log("Deleted requisition " + pr.getReqNo());
    }

    @Override
    @Transactional
    public void approveRequisition(Long id) {
        PurchaseRequisition pr = prRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Requisition not found"));
        if (pr.getStatus() != PurchaseRequisition.Status.DRAFT) {
            throw new BusinessRuleException("Only DRAFT requisition can be approved");
        }
        pr.setStatus(PurchaseRequisition.Status.APPROVED);
        prRepo.save(pr);
        auditService.log("Approved requisition " + pr.getReqNo());
    }

    @Override
    @Transactional
    public void cancelRequisition(Long id) {
        PurchaseRequisition pr = prRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Requisition not found"));
        if (pr.getStatus() != PurchaseRequisition.Status.DRAFT && pr.getStatus() != PurchaseRequisition.Status.APPROVED) {
            throw new BusinessRuleException("Cannot cancel");
        }
        pr.setStatus(PurchaseRequisition.Status.CANCELLED);
        prRepo.save(pr);
        auditService.log("Cancelled requisition " + pr.getReqNo());
    }

    @Override
    @Transactional
    public PurchaseOrder convertRequisitionToPo(Long id, ConvertReqRequest req) {
        PurchaseRequisition pr = prRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Requisition not found"));
        if (pr.getStatus() != PurchaseRequisition.Status.APPROVED) {
            throw new BusinessRuleException("Only APPROVED requisition can become PO");
        }

        OrderLineRequest line = new OrderLineRequest();
        line.setMaterialId(pr.getMaterial().getId());
        line.setQuantity(pr.getQuantity());
        line.setRate(req.getRate());

        OrderCreateRequest poReq = new OrderCreateRequest();
        poReq.setPartyId(req.getSupplierId());
        poReq.setLines(List.of(line));

        PurchaseOrder po = purchaseOrderService.createPurchaseOrder(poReq);
        pr.setStatus(PurchaseRequisition.Status.CONVERTED);
        prRepo.save(pr);
        auditService.log("Converted requisition " + pr.getReqNo() + " to PO " + po.getPoNo());
        return po;
    }
}

