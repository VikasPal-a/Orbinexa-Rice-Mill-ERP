package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.InvoicePaymentRequest;
import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.SupplierPaymentSummary;
import com.orbinexa.erp.entity.PurchaseInvoice;

import java.util.List;

/**
 * ISP-compliant service contract dedicated solely to Purchase Invoices & Supplier Settlement.
 */
public interface PurchaseInvoiceService {
    List<PurchaseInvoice> getPurchaseInvoices(PurchaseInvoice.Status status, PurchaseInvoice.PaymentStatus paymentStatus, Long supplierId);
    PagedResponse<PurchaseInvoice> getPurchaseInvoicesPaged(int page, int size, String search, PurchaseInvoice.Status status, PurchaseInvoice.PaymentStatus paymentStatus, Long supplierId, boolean cancelledOnly);
    List<PurchaseInvoice> getCancelledInvoices();
    List<PurchaseInvoice> getPendingPaymentInvoices();
    List<SupplierPaymentSummary> getSupplierPaymentSummary();
    PurchaseInvoice createPurchaseInvoice(Long grnId);
    PurchaseInvoice approvePurchaseInvoice(Long invoiceId);
    PurchaseInvoice recordInvoicePayment(Long invoiceId, InvoicePaymentRequest req);
    void cancelPurchaseInvoice(Long invoiceId);
}

