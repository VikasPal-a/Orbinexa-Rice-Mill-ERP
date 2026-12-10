package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.CustomerPaymentSummary;
import com.orbinexa.erp.dto.ErpDtos.InvoicePaymentRequest;
import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.SupplierPaymentSummary;
import com.orbinexa.erp.entity.PurchaseInvoice;
import com.orbinexa.erp.entity.SalesInvoice;

import java.util.List;

/**
 * Dedicated SRP service for centralized Financial Settlement (Supplier Payables + Customer Receivables).
 */
public interface FinancialSettlementService {
    List<PurchaseInvoice> getSupplierPayableInvoices();
    PagedResponse<PurchaseInvoice> getSupplierPayableInvoicesPaged(int page, int size, String search, PurchaseInvoice.PaymentStatus paymentStatus);
    List<SupplierPaymentSummary> getSupplierPaymentSummary();
    PurchaseInvoice payPurchaseInvoice(Long invoiceId, InvoicePaymentRequest req);

    List<SalesInvoice> getCustomerReceivableInvoices();
    PagedResponse<SalesInvoice> getCustomerReceivableInvoicesPaged(int page, int size, String search, SalesInvoice.PaymentStatus paymentStatus);
    List<CustomerPaymentSummary> getCustomerPaymentSummary();
    SalesInvoice collectSalesInvoice(Long invoiceId, InvoicePaymentRequest req);
}
