package com.orbinexa.erp.controller;

import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.service.DeliveryChallanService;
import com.orbinexa.erp.service.SalesInvoiceService;
import com.orbinexa.erp.service.SalesOrderService;
import com.orbinexa.erp.service.SalesReturnService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SalesController {

    private final SalesOrderService salesOrderService;
    private final DeliveryChallanService deliveryChallanService;
    private final SalesInvoiceService salesInvoiceService;
    private final SalesReturnService salesReturnService;

    // --- Sales Orders ---
    @GetMapping("/orders")
    public List<SalesOrder> getOrders(
            @RequestParam(required = false) SalesOrder.Status status,
            @RequestParam(required = false) Long customerId) {
        return salesOrderService.getSalesOrders(status, customerId);
    }

    @GetMapping("/orders/paged")
    public PagedResponse<SalesOrder> getOrdersPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) SalesOrder.Status status,
            @RequestParam(required = false) Long customerId) {
        return salesOrderService.getSalesOrdersPaged(page, size, search, status, customerId);
    }

    @PostMapping("/orders")
    @PreAuthorize("hasAuthority('PERM_SO')")
    public SalesOrder createOrder(@Valid @RequestBody SalesOrderCreateRequest req) {
        return salesOrderService.createSalesOrder(req);
    }

    @PutMapping("/orders/{id}")
    @PreAuthorize("hasAuthority('PERM_SO')")
    public SalesOrder updateOrder(@PathVariable Long id, @Valid @RequestBody SalesOrderCreateRequest req) {
        return salesOrderService.updateSalesOrder(id, req);
    }

    @DeleteMapping("/orders/{id}")
    @PreAuthorize("hasAuthority('PERM_SO')")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        salesOrderService.deleteSalesOrder(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/orders/{id}/approve")
    @PreAuthorize("hasAuthority('PERM_SO') or hasAuthority('PERM_ADM') or hasRole('Admin')")
    public ResponseEntity<Void> approveOrder(@PathVariable Long id) {
        salesOrderService.approveSalesOrder(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/orders/{id}/cancel")
    @PreAuthorize("hasAuthority('PERM_SO')")
    public ResponseEntity<Void> cancelOrder(@PathVariable Long id) {
        salesOrderService.cancelSalesOrder(id);
        return ResponseEntity.ok().build();
    }

    // --- Delivery Challans (Weighbridge + E-Way Bill + Stock Deduction) ---
    @GetMapping("/challans")
    public List<DeliveryChallan> getChallans(
            @RequestParam(required = false) DeliveryChallan.Status status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) String vehicleNumber) {
        return deliveryChallanService.getDeliveryChallans(status, customerId, vehicleNumber);
    }

    @GetMapping("/challans/paged")
    public PagedResponse<DeliveryChallan> getChallansPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) DeliveryChallan.Status status,
            @RequestParam(required = false) Long customerId) {
        return deliveryChallanService.getDeliveryChallansPaged(page, size, search, status, customerId);
    }

    @PostMapping("/orders/{soId}/deliver")
    @PreAuthorize("hasAuthority('PERM_DC') or hasAuthority('PERM_SO')")
    public DeliveryChallan deliver(@PathVariable Long soId, @RequestBody(required = false) DeliveryDispatchRequest req) {
        return deliveryChallanService.deliverSalesOrder(soId, req);
    }

    // --- GST Sales Tax Invoices ---
    @GetMapping("/invoices")
    public List<SalesInvoice> getInvoices(
            @RequestParam(required = false) SalesInvoice.Status status,
            @RequestParam(required = false) SalesInvoice.PaymentStatus paymentStatus,
            @RequestParam(required = false) Long customerId) {
        return salesInvoiceService.getSalesInvoices(status, paymentStatus, customerId);
    }

    @GetMapping("/invoices/paged")
    public PagedResponse<SalesInvoice> getInvoicesPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) SalesInvoice.Status status,
            @RequestParam(required = false) SalesInvoice.PaymentStatus paymentStatus,
            @RequestParam(required = false) Long customerId) {
        return salesInvoiceService.getSalesInvoicesPaged(page, size, search, status, paymentStatus, customerId);
    }

    @PostMapping("/challans/{dcId}/invoice")
    @PreAuthorize("hasAuthority('PERM_SI') or hasAuthority('PERM_SO')")
    public SalesInvoice createInvoice(@PathVariable Long dcId, @RequestBody(required = false) SalesInvoiceCreateRequest req) {
        return salesInvoiceService.createSalesInvoice(dcId, req);
    }

    @PostMapping("/invoices/{id}/cancel")
    @PreAuthorize("hasAuthority('PERM_SI')")
    public ResponseEntity<Void> cancelInvoice(@PathVariable Long id) {
        salesInvoiceService.cancelSalesInvoice(id);
        return ResponseEntity.ok().build();
    }

    // --- Sales Returns (Credit Notes) ---
    @GetMapping("/returns")
    public List<SalesReturn> getReturns() {
        return salesReturnService.getAllSalesReturns();
    }

    @GetMapping("/returns/paged")
    public PagedResponse<SalesReturn> getReturnsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {
        return salesReturnService.getSalesReturnsPaged(page, size, search);
    }

    @PostMapping("/returns")
    @PreAuthorize("hasAuthority('PERM_SI')")
    public SalesReturn createReturn(@Valid @RequestBody ReturnRequest req) {
        return salesReturnService.createSalesReturn(req);
    }

    @PutMapping("/returns/{id}")
    @PreAuthorize("hasAuthority('PERM_SI')")
    public SalesReturn updateReturn(@PathVariable Long id, @Valid @RequestBody ReturnRequest req) {
        return salesReturnService.updateSalesReturn(id, req);
    }
}
