package com.orbinexa.erp.service;
import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import java.util.*;
public interface InventoryProductionService {
    List<Map<String, Object>> getCurrentStockSummary(); List<StockLedger> getRecentStockLedger();
    void adjustStock(StockAdjustRequest req); ProductionOrder createProductionOrder(ProductionRequest req);
    void cancelProductionOrder(Long id); List<ProductionOrder> getAllProductionOrders();
}
