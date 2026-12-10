package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.SalesOrderCreateRequest;
import com.orbinexa.erp.entity.SalesOrder;

import java.util.List;

/**
 * ISP-segregated service contract for Sales Orders (O2C).
 */
public interface SalesOrderService {
    List<SalesOrder> getSalesOrders(SalesOrder.Status status, Long customerId);
    PagedResponse<SalesOrder> getSalesOrdersPaged(int page, int size, String search, SalesOrder.Status status, Long customerId);
    SalesOrder createSalesOrder(SalesOrderCreateRequest req);
    SalesOrder updateSalesOrder(Long id, SalesOrderCreateRequest req);
    void deleteSalesOrder(Long id);
    void approveSalesOrder(Long id);
    void cancelSalesOrder(Long id);
}

