package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.ProductionOrder;
import com.orbinexa.erp.entity.StockLedger;
import com.orbinexa.erp.service.InventoryProductionService;
import com.orbinexa.erp.service.ProductionOrderService;
import com.orbinexa.erp.service.StockLedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Facade delegating to SRP/ISP-segregated StockLedgerService and ProductionOrderService
 * (maintaining backwards compatibility).
 */
@Service
@RequiredArgsConstructor
public class InventoryProductionServiceImpl implements InventoryProductionService {

    private final StockLedgerService stockLedgerService;
    private final ProductionOrderService productionOrderService;

    @Override public List<Map<String, Object>> getCurrentStockSummary() { return stockLedgerService.getCurrentStockSummary(); }
    @Override public List<StockLedger> getRecentStockLedger() { return stockLedgerService.getRecentStockLedger(); }
    @Override public PagedResponse<StockLedger> getStockLedgerPaged(int page, int size, String search, String transactionType, Long materialId) { return stockLedgerService.getStockLedgerPaged(page, size, search, transactionType, materialId); }
    @Override public void adjustStock(StockAdjustRequest req) { stockLedgerService.adjustStock(req); }

    @Override public List<ProductionOrder> getAllProductionOrders() { return productionOrderService.getAllProductionOrders(); }
    @Override public PagedResponse<ProductionOrder> getProductionOrdersPaged(int page, int size, String search, ProductionOrder.Status status) { return productionOrderService.getProductionOrdersPaged(page, size, search, status); }
    @Override public ProductionOrder createProductionOrder(ProductionRequest req) { return productionOrderService.createProductionOrder(req); }
    @Override public void cancelProductionOrder(Long id) { productionOrderService.cancelProductionOrder(id); }
}
