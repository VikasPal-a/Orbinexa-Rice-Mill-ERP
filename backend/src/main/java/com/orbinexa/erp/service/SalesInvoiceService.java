package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.SalesInvoiceCreateRequest;
import com.orbinexa.erp.entity.SalesInvoice;

import java.util.List;

/**
 * ISP-segregated service contract for Tax / GST Sales Invoices (O2C).
 */
public interface SalesInvoiceService {
    List<SalesInvoice> getSalesInvoices(SalesInvoice.Status status, SalesInvoice.PaymentStatus paymentStatus, Long customerId);
    PagedResponse<SalesInvoice> getSalesInvoicesPaged(int page, int size, String search, SalesInvoice.Status status, SalesInvoice.PaymentStatus paymentStatus, Long customerId);
    SalesInvoice createSalesInvoice(Long dcId, SalesInvoiceCreateRequest req);
    SalesInvoice createSalesInvoice(Long dcId);
    void cancelSalesInvoice(Long invoiceId);
}

