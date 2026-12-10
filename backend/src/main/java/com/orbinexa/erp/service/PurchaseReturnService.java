package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.ReturnRequest;
import com.orbinexa.erp.entity.PurchaseReturn;

import java.util.List;

/**
 * ISP-compliant service contract dedicated solely to Purchase Returns (Debit Notes).
 */
public interface PurchaseReturnService {
    List<PurchaseReturn> getPurchaseReturns(Long invoiceId, Long materialId);
    PagedResponse<PurchaseReturn> getPurchaseReturnsPaged(int page, int size, String search, Long invoiceId, Long materialId);
    PurchaseReturn createPurchaseReturn(ReturnRequest req);
    PurchaseReturn updatePurchaseReturn(Long returnId, ReturnRequest req);
}

