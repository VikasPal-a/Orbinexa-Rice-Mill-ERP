package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.DeliveryChallan;
import com.orbinexa.erp.entity.SalesInvoice;
import com.orbinexa.erp.entity.SalesOrder;
import com.orbinexa.erp.entity.SalesReturn;
import com.orbinexa.erp.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Facade delegating to SRP/ISP-segregated O2C services (maintaining backwards compatibility).
 */
@Service
@RequiredArgsConstructor
public class SalesServiceImpl implements SalesService {

    private final SalesOrderService salesOrderService;
    private final DeliveryChallanService deliveryChallanService;
    private final SalesInvoiceService salesInvoiceService;
    private final SalesReturnService salesReturnService;

    @Override public List<SalesOrder> getAllSalesOrders() { return salesOrderService.getSalesOrders(null, null); }
    @Override public List<SalesOrder> getSalesOrders(SalesOrder.Status status, Long customerId) { return salesOrderService.getSalesOrders(status, customerId); }
    @Override public PagedResponse<SalesOrder> getSalesOrdersPaged(int page, int size, String search, SalesOrder.Status status, Long customerId) { return salesOrderService.getSalesOrdersPaged(page, size, search, status, customerId); }
    @Override public SalesOrder createSalesOrder(SalesOrderCreateRequest req) { return salesOrderService.createSalesOrder(req); }
    @Override public SalesOrder updateSalesOrder(Long id, SalesOrderCreateRequest req) { return salesOrderService.updateSalesOrder(id, req); }
    @Override public void deleteSalesOrder(Long id) { salesOrderService.deleteSalesOrder(id); }
    @Override public void approveSalesOrder(Long id) { salesOrderService.approveSalesOrder(id); }
    @Override public void cancelSalesOrder(Long id) { salesOrderService.cancelSalesOrder(id); }

    @Override public List<DeliveryChallan> getAllDeliveryChallans() { return deliveryChallanService.getDeliveryChallans(null, null, null); }
    @Override public List<DeliveryChallan> getDeliveryChallans(DeliveryChallan.Status status, Long customerId, String vehicleNumber) { return deliveryChallanService.getDeliveryChallans(status, customerId, vehicleNumber); }
    @Override public PagedResponse<DeliveryChallan> getDeliveryChallansPaged(int page, int size, String search, DeliveryChallan.Status status, Long customerId) { return deliveryChallanService.getDeliveryChallansPaged(page, size, search, status, customerId); }
    @Override public DeliveryChallan deliverSalesOrder(Long soId, DeliveryDispatchRequest req) { return deliveryChallanService.deliverSalesOrder(soId, req); }
    @Override public DeliveryChallan deliverSalesOrder(Long soId) { return deliveryChallanService.deliverSalesOrder(soId); }

    @Override public List<SalesInvoice> getAllSalesInvoices() { return salesInvoiceService.getSalesInvoices(null, null, null); }
    @Override public List<SalesInvoice> getSalesInvoices(SalesInvoice.Status status, SalesInvoice.PaymentStatus paymentStatus, Long customerId) { return salesInvoiceService.getSalesInvoices(status, paymentStatus, customerId); }
    @Override public PagedResponse<SalesInvoice> getSalesInvoicesPaged(int page, int size, String search, SalesInvoice.Status status, SalesInvoice.PaymentStatus paymentStatus, Long customerId) { return salesInvoiceService.getSalesInvoicesPaged(page, size, search, status, paymentStatus, customerId); }
    @Override public SalesInvoice createSalesInvoice(Long dcId, SalesInvoiceCreateRequest req) { return salesInvoiceService.createSalesInvoice(dcId, req); }
    @Override public SalesInvoice createSalesInvoice(Long dcId) { return salesInvoiceService.createSalesInvoice(dcId); }
    @Override public void cancelSalesInvoice(Long invoiceId) { salesInvoiceService.cancelSalesInvoice(invoiceId); }

    @Override public SalesReturn createSalesReturn(ReturnRequest req) { return salesReturnService.createSalesReturn(req); }
    @Override public SalesReturn updateSalesReturn(Long returnId, ReturnRequest req) { return salesReturnService.updateSalesReturn(returnId, req); }
    @Override public List<SalesReturn> getAllSalesReturns() { return salesReturnService.getAllSalesReturns(); }
    @Override public PagedResponse<SalesReturn> getSalesReturnsPaged(int page, int size, String search) { return salesReturnService.getSalesReturnsPaged(page, size, search); }
}
