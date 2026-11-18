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

@RestController
@RequestMapping("/api/procurement")
@RequiredArgsConstructor
public class ProcurementController {

    private final ProcurementService procurementService;

    // --- Purchase Requisition (PR) ---
    @GetMapping("/requisitions")
    public List<PurchaseRequisition> getRequisitions() {
        return procurementService.getAllRequisitions();
    }

    @PostMapping("/requisitions")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public PurchaseRequisition createRequisition(@Valid @RequestBody RequisitionRequest req) {
        return procurementService.createRequisition(req);
    }

    @PutMapping("/requisitions/{id}")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public PurchaseRequisition updateRequisition(@PathVariable Long id, @Valid @RequestBody RequisitionRequest req) {
        return procurementService.updateRequisition(id, req);
    }

    @DeleteMapping("/requisitions/{id}")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public ResponseEntity<Void> deleteRequisition(@PathVariable Long id) {
        procurementService.deleteRequisition(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/requisitions/{id}/approve")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public ResponseEntity<Void> approveRequisition(@PathVariable Long id) {
        procurementService.approveRequisition(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/requisitions/{id}/cancel")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public ResponseEntity<Void> cancelRequisition(@PathVariable Long id) {
        procurementService.cancelRequisition(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/requisitions/{id}/convert")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public PurchaseOrder convertRequisitionToPo(@PathVariable Long id, @Valid @RequestBody ConvertReqRequest req) {
        return procurementService.convertRequisitionToPo(id, req);
    }

    // --- Purchase Order (PO) ---
    @GetMapping("/orders")
    public List<PurchaseOrder> getPos() {
        return procurementService.getAllPurchaseOrders();
    }

    @PostMapping("/orders")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public PurchaseOrder createPo(@Valid @RequestBody OrderCreateRequest req) {
        return procurementService.createPurchaseOrder(req);
    }

    @PutMapping("/orders/{id}")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public PurchaseOrder updatePo(@PathVariable Long id, @Valid @RequestBody OrderCreateRequest req) {
        return procurementService.updatePurchaseOrder(id, req);
    }

    @DeleteMapping("/orders/{id}")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public ResponseEntity<Void> deletePo(@PathVariable Long id) {
        procurementService.deletePurchaseOrder(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/orders/{id}/approve")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public ResponseEntity<Void> approvePo(@PathVariable Long id) {
        procurementService.approvePurchaseOrder(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/orders/{id}/cancel")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public ResponseEntity<Void> cancelPo(@PathVariable Long id) {
        procurementService.cancelPurchaseOrder(id);
        return ResponseEntity.ok().build();
    }

    // --- Goods Receipt Note (GRN) ---
    @GetMapping("/grn")
    public List<GoodsReceipt> getGrns() {
        return procurementService.getAllGoodsReceipts();
    }

    @PostMapping("/orders/{poId}/receive")
    @PreAuthorize("hasAuthority('PERM_GRN')")
    public GoodsReceipt receiveGoods(@PathVariable Long poId) {
        return procurementService.receiveGoods(poId);
    }

    @PutMapping("/grn/{id}")
    @PreAuthorize("hasAuthority('PERM_GRN')")
    public GoodsReceipt updateGrn(@PathVariable Long id, @Valid @RequestBody GrnUpdateRequest req) {
        return procurementService.updateGoodsReceipt(id, req);
    }

    @DeleteMapping("/grn/{id}")
    @PreAuthorize("hasAuthority('PERM_GRN')")
    public ResponseEntity<Void> deleteGrn(@PathVariable Long id) {
        procurementService.deleteGoodsReceipt(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/grn/{grnId}/qc")
    @PreAuthorize("hasAuthority('PERM_QC')")
    public ResponseEntity<Void> qc(@PathVariable Long grnId, @RequestParam boolean accepted) {
        procurementService.performQualityCheck(grnId, accepted);
        return ResponseEntity.ok().build();
    }

    // --- Invoices & Returns ---
    @GetMapping("/invoices")
    public List<PurchaseInvoice> getInvoices() {
        return procurementService.getAllPurchaseInvoices();
    }

    @PostMapping("/grn/{grnId}/invoice")
    @PreAuthorize("hasAuthority('PERM_PI')")
    public PurchaseInvoice createInvoice(@PathVariable Long grnId) {
        return procurementService.createPurchaseInvoice(grnId);
    }

    @PostMapping("/invoices/{id}/cancel")
    @PreAuthorize("hasAuthority('PERM_PI')")
    public ResponseEntity<Void> cancelInvoice(@PathVariable Long id) {
        procurementService.cancelPurchaseInvoice(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/returns")
    public List<PurchaseReturn> getReturns() {
        return procurementService.getAllPurchaseReturns();
    }

    @PostMapping("/returns")
    @PreAuthorize("hasAuthority('PERM_PI')")
    public PurchaseReturn createReturn(@Valid @RequestBody ReturnRequest req) {
        return procurementService.createPurchaseReturn(req);
    }
}
