package com.orbinexa.erp.controller;
import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.service.ProcurementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/procurement") @RequiredArgsConstructor
public class ProcurementController {
    private final ProcurementService procurementService;
    @GetMapping("/orders") public List<PurchaseOrder> getPos() { return procurementService.getAllPurchaseOrders(); }
    @PostMapping("/orders") @PreAuthorize("hasAuthority('PERM_PO')") public PurchaseOrder createPo(@Valid @RequestBody OrderCreateRequest req) { return procurementService.createPurchaseOrder(req); }
    @PostMapping("/orders/{id}/approve") @PreAuthorize("hasAuthority('PERM_PO')") public ResponseEntity<Void> approvePo(@PathVariable Long id) { procurementService.approvePurchaseOrder(id); return ResponseEntity.ok().build(); }
    @PostMapping("/orders/{id}/cancel") @PreAuthorize("hasAuthority('PERM_PO')") public ResponseEntity<Void> cancelPo(@PathVariable Long id) { procurementService.cancelPurchaseOrder(id); return ResponseEntity.ok().build(); }
    @GetMapping("/grn") public List<GoodsReceipt> getGrns() { return procurementService.getAllGoodsReceipts(); }
    @PostMapping("/orders/{poId}/receive") @PreAuthorize("hasAuthority('PERM_GRN')") public GoodsReceipt receiveGoods(@PathVariable Long poId) { return procurementService.receiveGoods(poId); }
    @PostMapping("/grn/{grnId}/qc") @PreAuthorize("hasAuthority('PERM_QC')") public ResponseEntity<Void> qc(@PathVariable Long grnId, @RequestParam boolean accepted) { procurementService.performQualityCheck(grnId, accepted); return ResponseEntity.ok().build(); }
    @GetMapping("/invoices") public List<PurchaseInvoice> getInvoices() { return procurementService.getAllPurchaseInvoices(); }
    @PostMapping("/grn/{grnId}/invoice") @PreAuthorize("hasAuthority('PERM_PI')") public PurchaseInvoice createInvoice(@PathVariable Long grnId) { return procurementService.createPurchaseInvoice(grnId); }
    @PostMapping("/invoices/{id}/cancel") @PreAuthorize("hasAuthority('PERM_PI')") public ResponseEntity<Void> cancelInvoice(@PathVariable Long id) { procurementService.cancelPurchaseInvoice(id); return ResponseEntity.ok().build(); }
}
