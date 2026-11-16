package com.orbinexa.erp.controller;
import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.service.InventoryProductionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/inventory") @RequiredArgsConstructor
public class InventoryProductionController {
    private final InventoryProductionService invService;
    @GetMapping("/stock") public List<Map<String, Object>> getStock() { return invService.getCurrentStockSummary(); }
    @GetMapping("/ledger") public List<StockLedger> getLedger() { return invService.getRecentStockLedger(); }
    @PostMapping("/adjust") @PreAuthorize("hasAuthority('PERM_PRD')") public ResponseEntity<Void> adjust(@Valid @RequestBody StockAdjustRequest req) { invService.adjustStock(req); return ResponseEntity.ok().build(); }
    @GetMapping("/production") public List<ProductionOrder> getProduction() { return invService.getAllProductionOrders(); }
    @PostMapping("/production") @PreAuthorize("hasAuthority('PERM_PRD')") public ProductionOrder produce(@Valid @RequestBody ProductionRequest req) { return invService.createProductionOrder(req); }
    @PostMapping("/production/{id}/cancel") @PreAuthorize("hasAuthority('PERM_PRD')") public ResponseEntity<Void> cancelProduction(@PathVariable Long id) { invService.cancelProductionOrder(id); return ResponseEntity.ok().build(); }
}
