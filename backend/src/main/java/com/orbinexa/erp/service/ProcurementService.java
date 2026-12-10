package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;

import java.util.List;

public interface ProcurementService {

    // Purchase Requisition (PR)
    List<PurchaseRequisition> getAllRequisitions();
    PurchaseRequisition createRequisition(RequisitionRequest req);
    PurchaseRequisition updateRequisition(Long id, RequisitionRequest req);
    void deleteRequisition(Long id);
    void approveRequisition(Long id);
    void cancelRequisition(Long id);
    PurchaseOrder convertRequisitionToPo(Long id, ConvertReqRequest req);

    // Purchase Order (PO)
    List<PurchaseOrder> getAllPurchaseOrders();
    PurchaseOrder createPurchaseOrder(OrderCreateRequest req);
    PurchaseOrder updatePurchaseOrder(Long id, OrderCreateRequest req);
    void deletePurchaseOrder(Long id);
    void approvePurchaseOrder(Long id);
    void cancelPurchaseOrder(Long id);

    // Goods Receipt Note (GRN)
    List<GoodsReceipt> getAllGoodsReceipts();
    GoodsReceipt receiveGoods(Long poId, ReceiveGoodsRequest req);
    GoodsReceipt receiveGoods(Long poId);
    GoodsReceipt updateGoodsReceipt(Long id, GrnUpdateRequest req);
    void deleteGoodsReceipt(Long id);
    void performQualityCheck(Long grnId, boolean accepted);

    // Invoices
    List<PurchaseInvoice> getAllPurchaseInvoices();
    PurchaseInvoice createPurchaseInvoice(Long grnId);
    PurchaseInvoice approvePurchaseInvoice(Long invoiceId);
    PurchaseInvoice recordInvoicePayment(Long invoiceId, InvoicePaymentRequest req);
    void cancelPurchaseInvoice(Long invoiceId);

    // Returns
    List<PurchaseReturn> getAllPurchaseReturns();
    PurchaseReturn createPurchaseReturn(ReturnRequest req);
    PurchaseReturn updatePurchaseReturn(Long returnId, ReturnRequest req);
}
