package com.orbinexa.erp.controller;

import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.service.ProductionOrderService;
import com.orbinexa.erp.service.StockLedgerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryProductionController {
    private final StockLedgerService stockLedgerService;
    private final ProductionOrderService productionOrderService;

    @GetMapping("/stock")
    public List<Map<String, Object>> getStock() {
        return stockLedgerService.getCurrentStockSummary();
    }

    @GetMapping("/ledger")
    public List<StockLedger> getLedger() {
        return stockLedgerService.getRecentStockLedger();
    }

    @GetMapping("/ledger/paged")
    public PagedResponse<StockLedger> getLedgerPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String transactionType,
            @RequestParam(required = false) Long materialId) {
        return stockLedgerService.getStockLedgerPaged(page, size, search, transactionType, materialId);
    }

    @PostMapping("/adjust")
    @PreAuthorize("hasAuthority('PERM_PRD')")
    public ResponseEntity<Void> adjust(@Valid @RequestBody StockAdjustRequest req) {
        stockLedgerService.adjustStock(req);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/production")
    public List<ProductionOrder> getProduction() {
        return productionOrderService.getAllProductionOrders();
    }

    @GetMapping("/production/paged")
    public PagedResponse<ProductionOrder> getProductionPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ProductionOrder.Status status) {
        return productionOrderService.getProductionOrdersPaged(page, size, search, status);
    }

    @PostMapping("/production")
    @PreAuthorize("hasAuthority('PERM_PRD')")
    public ProductionOrder produce(@Valid @RequestBody ProductionRequest req) {
        return productionOrderService.createProductionOrder(req);
    }

    @PostMapping("/production/{id}/cancel")
    @PreAuthorize("hasAuthority('PERM_PRD')")
    public ResponseEntity<Void> cancelProduction(@PathVariable Long id) {
        productionOrderService.cancelProductionOrder(id);
        return ResponseEntity.ok().build();
    }
}
