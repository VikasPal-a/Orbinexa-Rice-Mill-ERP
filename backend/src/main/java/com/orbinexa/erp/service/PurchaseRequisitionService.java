package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;

import java.util.List;

/**
 * ISP-compliant service contract dedicated solely to Purchase Requisitions (PR).
 */
public interface PurchaseRequisitionService {
    List<PurchaseRequisition> getRequisitions(PurchaseRequisition.Status status, Long materialId);
    PagedResponse<PurchaseRequisition> getRequisitionsPaged(int page, int size, String search, PurchaseRequisition.Status status, Long materialId);
    PurchaseRequisition createRequisition(RequisitionRequest req);
    PurchaseRequisition updateRequisition(Long id, RequisitionRequest req);
    void deleteRequisition(Long id);
    void approveRequisition(Long id);
    void cancelRequisition(Long id);
    PurchaseOrder convertRequisitionToPo(Long id, ConvertReqRequest req);
}

