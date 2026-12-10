package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.OrderCreateRequest;
import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.PurchaseOrder;

import java.util.List;

/**
 * ISP-compliant service contract dedicated solely to Purchase Orders (PO).
 */
public interface PurchaseOrderService {
    List<PurchaseOrder> getPurchaseOrders(PurchaseOrder.Status status, Long supplierId);
    PagedResponse<PurchaseOrder> getPurchaseOrdersPaged(int page, int size, String search, PurchaseOrder.Status status, Long supplierId);
    PurchaseOrder createPurchaseOrder(OrderCreateRequest req);
    PurchaseOrder updatePurchaseOrder(Long id, OrderCreateRequest req);
    void deletePurchaseOrder(Long id);
    void approvePurchaseOrder(Long id);
    void cancelPurchaseOrder(Long id);
}

