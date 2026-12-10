package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import java.util.*;

public interface InventoryProductionService {
    List<Map<String, Object>> getCurrentStockSummary();
    List<StockLedger> getRecentStockLedger();
    PagedResponse<StockLedger> getStockLedgerPaged(int page, int size, String search, String transactionType, Long materialId);
    void adjustStock(StockAdjustRequest req);
    ProductionOrder createProductionOrder(ProductionRequest req);
    void cancelProductionOrder(Long id);
    List<ProductionOrder> getAllProductionOrders();
    PagedResponse<ProductionOrder> getProductionOrdersPaged(int page, int size, String search, ProductionOrder.Status status);
}
