package com.orbinexa.erp.controller;

import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ISP & DIP compliant Procurement Controller depending on segregated P2P service interfaces
 * and exposing indexed filter endpoints across all P2P APIs.
 */
@RestController
@RequestMapping("/api/procurement")
@RequiredArgsConstructor
public class ProcurementController {

    private final PurchaseRequisitionService requisitionService;
    private final PurchaseOrderService purchaseOrderService;
    private final GoodsReceiptService goodsReceiptService;
    private final PurchaseInvoiceService purchaseInvoiceService;
    private final PurchaseReturnService purchaseReturnService;

    // --- Purchase Requisition (PR) ---
    @GetMapping("/requisitions")
    public List<PurchaseRequisition> getRequisitions(
            @RequestParam(required = false) PurchaseRequisition.Status status,
            @RequestParam(required = false) Long materialId) {
        return requisitionService.getRequisitions(status, materialId);
    }

    @GetMapping("/requisitions/paged")
    public PagedResponse<PurchaseRequisition> getRequisitionsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PurchaseRequisition.Status status,
            @RequestParam(required = false) Long materialId) {
        return requisitionService.getRequisitionsPaged(page, size, search, status, materialId);
    }

    @PostMapping("/requisitions")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public PurchaseRequisition createRequisition(@Valid @RequestBody RequisitionRequest req) {
        return requisitionService.createRequisition(req);
    }

    @PutMapping("/requisitions/{id}")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public PurchaseRequisition updateRequisition(@PathVariable Long id, @Valid @RequestBody RequisitionRequest req) {
        return requisitionService.updateRequisition(id, req);
    }

    @DeleteMapping("/requisitions/{id}")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public ResponseEntity<Void> deleteRequisition(@PathVariable Long id) {
        requisitionService.deleteRequisition(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/requisitions/{id}/approve")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public ResponseEntity<Void> approveRequisition(@PathVariable Long id) {
        requisitionService.approveRequisition(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/requisitions/{id}/cancel")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public ResponseEntity<Void> cancelRequisition(@PathVariable Long id) {
        requisitionService.cancelRequisition(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/requisitions/{id}/convert")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public PurchaseOrder convertRequisitionToPo(@PathVariable Long id, @Valid @RequestBody ConvertReqRequest req) {
        return requisitionService.convertRequisitionToPo(id, req);
    }

    // --- Purchase Order (PO) ---
    @GetMapping("/orders")
    public List<PurchaseOrder> getPos(
            @RequestParam(required = false) PurchaseOrder.Status status,
            @RequestParam(required = false) Long supplierId) {
        return purchaseOrderService.getPurchaseOrders(status, supplierId);
    }

    @GetMapping("/orders/paged")
    public PagedResponse<PurchaseOrder> getPosPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PurchaseOrder.Status status,
            @RequestParam(required = false) Long supplierId) {
        return purchaseOrderService.getPurchaseOrdersPaged(page, size, search, status, supplierId);
    }

    @PostMapping("/orders")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public PurchaseOrder createPo(@Valid @RequestBody OrderCreateRequest req) {
        return purchaseOrderService.createPurchaseOrder(req);
    }

    @PutMapping("/orders/{id}")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public PurchaseOrder updatePo(@PathVariable Long id, @Valid @RequestBody OrderCreateRequest req) {
        return purchaseOrderService.updatePurchaseOrder(id, req);
    }

    @DeleteMapping("/orders/{id}")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public ResponseEntity<Void> deletePo(@PathVariable Long id) {
        purchaseOrderService.deletePurchaseOrder(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/orders/{id}/approve")
    @PreAuthorize("hasAuthority('PERM_ADM') or hasRole('Admin') or hasAuthority('PERM_PO')")
    public ResponseEntity<Void> approvePo(@PathVariable Long id) {
        purchaseOrderService.approvePurchaseOrder(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/orders/{id}/cancel")
    @PreAuthorize("hasAuthority('PERM_PO')")
    public ResponseEntity<Void> cancelPo(@PathVariable Long id) {
        purchaseOrderService.cancelPurchaseOrder(id);
        return ResponseEntity.ok().build();
    }

    // --- Goods Receipt Note (GRN) & Weighbridge Integration ---
    @GetMapping("/grn")
    public List<GoodsReceipt> getGrns(
            @RequestParam(required = false) GoodsReceipt.Status status,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String truckNumber) {
        return goodsReceiptService.getGoodsReceipts(status, supplierId, truckNumber);
    }

    @GetMapping("/grn/paged")
    public PagedResponse<GoodsReceipt> getGrnsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) GoodsReceipt.Status status,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String truckNumber) {
        return goodsReceiptService.getGoodsReceiptsPaged(page, size, search, status, supplierId, truckNumber);
    }

    @PostMapping("/orders/{poId}/receive")
    @PreAuthorize("hasAuthority('PERM_GRN') or hasAuthority('PERM_PO')")
    public GoodsReceipt receiveGoods(@PathVariable Long poId, @RequestBody(required = false) ReceiveGoodsRequest req) {
        return goodsReceiptService.receiveGoods(poId, req);
    }

    @PutMapping("/grn/{id}")
    @PreAuthorize("hasAuthority('PERM_GRN') or hasAuthority('PERM_PO')")
    public GoodsReceipt updateGrn(@PathVariable Long id, @Valid @RequestBody GrnUpdateRequest req) {
        return goodsReceiptService.updateGoodsReceipt(id, req);
    }

    @DeleteMapping("/grn/{id}")
    @PreAuthorize("hasAuthority('PERM_GRN') or hasAuthority('PERM_PO')")
    public ResponseEntity<Void> deleteGrn(@PathVariable Long id) {
        goodsReceiptService.deleteGoodsReceipt(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/grn/{grnId}/qc")
    @PreAuthorize("hasAuthority('PERM_QC')")
    public ResponseEntity<Void> qc(@PathVariable Long grnId, @RequestParam boolean accepted) {
        goodsReceiptService.performQualityCheck(grnId, accepted);
        return ResponseEntity.ok().build();
    }

    // --- Invoices, Admin Approval & Supplier Settlement ---
    @GetMapping("/invoices")
    public List<PurchaseInvoice> getInvoices(
            @RequestParam(required = false) PurchaseInvoice.Status status,
            @RequestParam(required = false) PurchaseInvoice.PaymentStatus paymentStatus,
            @RequestParam(required = false) Long supplierId) {
        return purchaseInvoiceService.getPurchaseInvoices(status, paymentStatus, supplierId);
    }

    @GetMapping("/invoices/paged")
    public PagedResponse<PurchaseInvoice> getInvoicesPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PurchaseInvoice.Status status,
            @RequestParam(required = false) PurchaseInvoice.PaymentStatus paymentStatus,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(defaultValue = "false") boolean cancelledOnly) {
        return purchaseInvoiceService.getPurchaseInvoicesPaged(page, size, search, status, paymentStatus, supplierId, cancelledOnly);
    }

    @GetMapping("/invoices/cancelled")
    public List<PurchaseInvoice> getCancelledInvoices() {
        return purchaseInvoiceService.getCancelledInvoices();
    }

    @GetMapping("/invoices/pending-payment")
    public List<PurchaseInvoice> getPendingPaymentInvoices() {
        return purchaseInvoiceService.getPendingPaymentInvoices();
    }

    @GetMapping("/suppliers/payment-summary")
    public List<SupplierPaymentSummary> getSupplierPaymentSummary() {
        return purchaseInvoiceService.getSupplierPaymentSummary();
    }

    @PostMapping("/grn/{grnId}/invoice")
    @PreAuthorize("hasAuthority('PERM_PI') or hasAuthority('PERM_PO')")
    public PurchaseInvoice createInvoice(@PathVariable Long grnId) {
        return purchaseInvoiceService.createPurchaseInvoice(grnId);
    }

    @PostMapping("/invoices/{id}/approve")
    @PreAuthorize("hasAuthority('PERM_ADM') or hasRole('Admin')")
    public PurchaseInvoice approveInvoice(@PathVariable Long id) {
        return purchaseInvoiceService.approvePurchaseInvoice(id);
    }

    @PostMapping("/invoices/{id}/pay")
    @PreAuthorize("hasAuthority('PERM_PI') or hasAuthority('PERM_VCH') or hasAuthority('PERM_ADM') or hasRole('Admin')")
    public PurchaseInvoice payInvoice(@PathVariable Long id, @Valid @RequestBody InvoicePaymentRequest req) {
        return purchaseInvoiceService.recordInvoicePayment(id, req);
    }

    @PostMapping("/invoices/{id}/cancel")
    @PreAuthorize("hasAuthority('PERM_PI') or hasAuthority('PERM_ADM') or hasRole('Admin')")
    public ResponseEntity<Void> cancelInvoice(@PathVariable Long id) {
        purchaseInvoiceService.cancelPurchaseInvoice(id);
        return ResponseEntity.ok().build();
    }

    // --- Purchase Returns (Debit Notes) ---
    @GetMapping("/returns")
    public List<PurchaseReturn> getReturns(
            @RequestParam(required = false) Long invoiceId,
            @RequestParam(required = false) Long materialId) {
        return purchaseReturnService.getPurchaseReturns(invoiceId, materialId);
    }

    @GetMapping("/returns/paged")
    public PagedResponse<PurchaseReturn> getReturnsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long invoiceId,
            @RequestParam(required = false) Long materialId) {
        return purchaseReturnService.getPurchaseReturnsPaged(page, size, search, invoiceId, materialId);
    }

    @PostMapping("/returns")
    @PreAuthorize("hasAuthority('PERM_PI') or hasAuthority('PERM_ADM')")
    public PurchaseReturn createReturn(@Valid @RequestBody ReturnRequest req) {
        return purchaseReturnService.createPurchaseReturn(req);
    }

    @PutMapping("/returns/{id}")
    @PreAuthorize("hasAuthority('PERM_PI') or hasAuthority('PERM_ADM')")
    public PurchaseReturn updateReturn(@PathVariable Long id, @Valid @RequestBody ReturnRequest req) {
        return purchaseReturnService.updatePurchaseReturn(id, req);
    }
}
