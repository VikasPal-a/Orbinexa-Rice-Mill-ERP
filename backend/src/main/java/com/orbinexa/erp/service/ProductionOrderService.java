package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.ProductionRequest;
import com.orbinexa.erp.entity.ProductionOrder;

import java.util.List;

/**
 * ISP-segregated service contract for Rice Mill production runs and cancellations.
 */
public interface ProductionOrderService {
    List<ProductionOrder> getAllProductionOrders();
    PagedResponse<ProductionOrder> getProductionOrdersPaged(int page, int size, String search, ProductionOrder.Status status);
    ProductionOrder createProductionOrder(ProductionRequest req);
    void cancelProductionOrder(Long id);
}

