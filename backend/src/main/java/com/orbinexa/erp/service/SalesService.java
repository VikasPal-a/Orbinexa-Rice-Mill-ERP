package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;

import java.util.List;

public interface SalesService {
    List<SalesOrder> getSalesOrders(SalesOrder.Status status, Long customerId);
    PagedResponse<SalesOrder> getSalesOrdersPaged(int page, int size, String search, SalesOrder.Status status, Long customerId);
    List<SalesOrder> getAllSalesOrders();
    SalesOrder createSalesOrder(SalesOrderCreateRequest req);
    SalesOrder updateSalesOrder(Long id, SalesOrderCreateRequest req);
    void deleteSalesOrder(Long id);
    void approveSalesOrder(Long id);
    void cancelSalesOrder(Long id);

    List<DeliveryChallan> getDeliveryChallans(DeliveryChallan.Status status, Long customerId, String vehicleNumber);
    PagedResponse<DeliveryChallan> getDeliveryChallansPaged(int page, int size, String search, DeliveryChallan.Status status, Long customerId);
    List<DeliveryChallan> getAllDeliveryChallans();
    DeliveryChallan deliverSalesOrder(Long soId, DeliveryDispatchRequest req);
    DeliveryChallan deliverSalesOrder(Long soId);

    List<SalesInvoice> getSalesInvoices(SalesInvoice.Status status, SalesInvoice.PaymentStatus paymentStatus, Long customerId);
    PagedResponse<SalesInvoice> getSalesInvoicesPaged(int page, int size, String search, SalesInvoice.Status status, SalesInvoice.PaymentStatus paymentStatus, Long customerId);
    List<SalesInvoice> getAllSalesInvoices();
    SalesInvoice createSalesInvoice(Long dcId, SalesInvoiceCreateRequest req);
    SalesInvoice createSalesInvoice(Long dcId);
    void cancelSalesInvoice(Long invoiceId);

    SalesReturn createSalesReturn(ReturnRequest req);
    SalesReturn updateSalesReturn(Long returnId, ReturnRequest req);
    List<SalesReturn> getAllSalesReturns();
    PagedResponse<SalesReturn> getSalesReturnsPaged(int page, int size, String search);
}
