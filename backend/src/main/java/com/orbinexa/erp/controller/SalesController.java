package com.orbinexa.erp.controller;
import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.service.SalesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/sales") @RequiredArgsConstructor
public class SalesController {
    private final SalesService salesService;
    @GetMapping("/orders") public List<SalesOrder> getOrders() { return salesService.getAllSalesOrders(); }
    @PostMapping("/orders") @PreAuthorize("hasAuthority('PERM_SO')") public SalesOrder createOrder(@Valid @RequestBody OrderCreateRequest req) { return salesService.createSalesOrder(req); }
    @PostMapping("/orders/{id}/approve") @PreAuthorize("hasAuthority('PERM_SO')") public ResponseEntity<Void> approveOrder(@PathVariable Long id) { salesService.approveSalesOrder(id); return ResponseEntity.ok().build(); }
    @PostMapping("/orders/{id}/cancel") @PreAuthorize("hasAuthority('PERM_SO')") public ResponseEntity<Void> cancelOrder(@PathVariable Long id) { salesService.cancelSalesOrder(id); return ResponseEntity.ok().build(); }
    @GetMapping("/challans") public List<DeliveryChallan> getChallans() { return salesService.getAllDeliveryChallans(); }
    @PostMapping("/orders/{soId}/deliver") @PreAuthorize("hasAuthority('PERM_DC')") public DeliveryChallan deliver(@PathVariable Long soId) { return salesService.deliverSalesOrder(soId); }
    @GetMapping("/invoices") public List<SalesInvoice> getInvoices() { return salesService.getAllSalesInvoices(); }
    @PostMapping("/challans/{dcId}/invoice") @PreAuthorize("hasAuthority('PERM_SI')") public SalesInvoice createInvoice(@PathVariable Long dcId) { return salesService.createSalesInvoice(dcId); }
    @PostMapping("/invoices/{id}/cancel") @PreAuthorize("hasAuthority('PERM_SI')") public ResponseEntity<Void> cancelInvoice(@PathVariable Long id) { salesService.cancelSalesInvoice(id); return ResponseEntity.ok().build(); }
}
