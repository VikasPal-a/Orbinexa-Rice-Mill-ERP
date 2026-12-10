package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.ReturnRequest;
import com.orbinexa.erp.entity.SalesReturn;

import java.util.List;

/**
 * ISP-segregated service contract for Sales Returns (O2C).
 */
public interface SalesReturnService {
    List<SalesReturn> getAllSalesReturns();
    PagedResponse<SalesReturn> getSalesReturnsPaged(int page, int size, String search);
    SalesReturn createSalesReturn(ReturnRequest req);
    SalesReturn updateSalesReturn(Long returnId, ReturnRequest req);
}

