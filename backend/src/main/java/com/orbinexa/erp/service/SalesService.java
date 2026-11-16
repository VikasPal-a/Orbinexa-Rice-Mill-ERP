package com.orbinexa.erp.service;
import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import java.util.List;
public interface SalesService {
    SalesOrder createSalesOrder(OrderCreateRequest req); void approveSalesOrder(Long id); void cancelSalesOrder(Long id); List<SalesOrder> getAllSalesOrders();
    DeliveryChallan deliverSalesOrder(Long soId); List<DeliveryChallan> getAllDeliveryChallans();
    SalesInvoice createSalesInvoice(Long dcId); void cancelSalesInvoice(Long invoiceId); List<SalesInvoice> getAllSalesInvoices();
    SalesReturn createSalesReturn(ReturnRequest req); List<SalesReturn> getAllSalesReturns();
}
