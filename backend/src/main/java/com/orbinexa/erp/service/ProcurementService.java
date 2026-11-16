package com.orbinexa.erp.service;
import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import java.util.List;
public interface ProcurementService {
    PurchaseRequisition createRequisition(RequisitionRequest req); void approveRequisition(Long id); void cancelRequisition(Long id);
    PurchaseOrder convertRequisitionToPo(Long id, ConvertReqRequest req); List<PurchaseRequisition> getAllRequisitions();
    PurchaseOrder createPurchaseOrder(OrderCreateRequest req); void approvePurchaseOrder(Long id); void cancelPurchaseOrder(Long id); List<PurchaseOrder> getAllPurchaseOrders();
    GoodsReceipt receiveGoods(Long poId); void performQualityCheck(Long grnId, boolean accepted); List<GoodsReceipt> getAllGoodsReceipts();
    PurchaseInvoice createPurchaseInvoice(Long grnId); void cancelPurchaseInvoice(Long invoiceId); List<PurchaseInvoice> getAllPurchaseInvoices();
    PurchaseReturn createPurchaseReturn(ReturnRequest req); List<PurchaseReturn> getAllPurchaseReturns();
}
