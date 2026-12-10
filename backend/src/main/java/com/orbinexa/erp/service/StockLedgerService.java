package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.StockAdjustRequest;
import com.orbinexa.erp.entity.Material;
import com.orbinexa.erp.entity.StockLedger;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Centralized SRP/ISP service contract for stock ledger balance queries,
 * stock movement persistence, stock availability validation, and manual adjustments.
 */
public interface StockLedgerService {
    List<Map<String, Object>> getCurrentStockSummary();
    List<StockLedger> getRecentStockLedger();
    PagedResponse<StockLedger> getStockLedgerPaged(int page, int size, String search, String transactionType, Long materialId);
    void adjustStock(StockAdjustRequest req);

    BigDecimal getAvailableBalance(Long materialId);
    void ensureAvailableStock(Long materialId, BigDecimal requiredQty, String insufficientMessage);
    void recordMovement(
            Material material,
            BigDecimal quantityDelta,
            String referenceNo,
            String transactionType,
            String partyName,
            String warehouseName,
            String vehicleNumber,
            String remarks
    );
    void reverseMovements(String referenceNo);
}

