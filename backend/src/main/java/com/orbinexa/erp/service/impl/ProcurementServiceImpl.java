package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Facade delegating to SRP-segregated P2P services (maintaining backwards compatibility).
 */
@Service
@RequiredArgsConstructor
public class ProcurementServiceImpl implements ProcurementService {

    private final PurchaseRequisitionService requisitionService;
    private final PurchaseOrderService purchaseOrderService;
    private final GoodsReceiptService goodsReceiptService;
    private final PurchaseInvoiceService purchaseInvoiceService;
    private final PurchaseReturnService purchaseReturnService;

    @Override
    public List<PurchaseRequisition> getAllRequisitions() {
        return requisitionService.getRequisitions(null, null);
    }

    @Override
    public PurchaseRequisition createRequisition(RequisitionRequest req) {
        return requisitionService.createRequisition(req);
    }

    @Override
    public PurchaseRequisition updateRequisition(Long id, RequisitionRequest req) {
        return requisitionService.updateRequisition(id, req);
    }

    @Override
    public void deleteRequisition(Long id) {
        requisitionService.deleteRequisition(id);
    }

    @Override
    public void approveRequisition(Long id) {
        requisitionService.approveRequisition(id);
    }

    @Override
    public void cancelRequisition(Long id) {
        requisitionService.cancelRequisition(id);
    }

    @Override
    public PurchaseOrder convertRequisitionToPo(Long id, ConvertReqRequest req) {
        return requisitionService.convertRequisitionToPo(id, req);
    }

    @Override
    public List<PurchaseOrder> getAllPurchaseOrders() {
        return purchaseOrderService.getPurchaseOrders(null, null);
    }

    @Override
    public PurchaseOrder createPurchaseOrder(OrderCreateRequest req) {
        return purchaseOrderService.createPurchaseOrder(req);
    }

    @Override
    public PurchaseOrder updatePurchaseOrder(Long id, OrderCreateRequest req) {
        return purchaseOrderService.updatePurchaseOrder(id, req);
    }

    @Override
    public void deletePurchaseOrder(Long id) {
        purchaseOrderService.deletePurchaseOrder(id);
    }

    @Override
    public void approvePurchaseOrder(Long id) {
        purchaseOrderService.approvePurchaseOrder(id);
    }

    @Override
    public void cancelPurchaseOrder(Long id) {
        purchaseOrderService.cancelPurchaseOrder(id);
    }

    @Override
    public List<GoodsReceipt> getAllGoodsReceipts() {
        return goodsReceiptService.getGoodsReceipts(null, null, null);
    }

    @Override
    public GoodsReceipt receiveGoods(Long poId, ReceiveGoodsRequest req) {
        return goodsReceiptService.receiveGoods(poId, req);
    }

    @Override
    public GoodsReceipt receiveGoods(Long poId) {
        return goodsReceiptService.receiveGoods(poId);
    }

    @Override
    public GoodsReceipt updateGoodsReceipt(Long id, GrnUpdateRequest req) {
        return goodsReceiptService.updateGoodsReceipt(id, req);
    }

    @Override
    public void deleteGoodsReceipt(Long id) {
        goodsReceiptService.deleteGoodsReceipt(id);
    }

    @Override
    public void performQualityCheck(Long grnId, boolean accepted) {
        goodsReceiptService.performQualityCheck(grnId, accepted);
    }

    @Override
    public List<PurchaseInvoice> getAllPurchaseInvoices() {
        return purchaseInvoiceService.getPurchaseInvoices(null, null, null);
    }

    @Override
    public PurchaseInvoice createPurchaseInvoice(Long grnId) {
        return purchaseInvoiceService.createPurchaseInvoice(grnId);
    }

    @Override
    public PurchaseInvoice approvePurchaseInvoice(Long invoiceId) {
        return purchaseInvoiceService.approvePurchaseInvoice(invoiceId);
    }

    @Override
    public PurchaseInvoice recordInvoicePayment(Long invoiceId, InvoicePaymentRequest req) {
        return purchaseInvoiceService.recordInvoicePayment(invoiceId, req);
    }

    @Override
    public void cancelPurchaseInvoice(Long invoiceId) {
        purchaseInvoiceService.cancelPurchaseInvoice(invoiceId);
    }

    @Override
    public List<PurchaseReturn> getAllPurchaseReturns() {
        return purchaseReturnService.getPurchaseReturns(null, null);
    }

    @Override
    public PurchaseReturn createPurchaseReturn(ReturnRequest req) {
        return purchaseReturnService.createPurchaseReturn(req);
    }

    @Override
    public PurchaseReturn updatePurchaseReturn(Long returnId, ReturnRequest req) {
        return purchaseReturnService.updatePurchaseReturn(returnId, req);
    }
}
