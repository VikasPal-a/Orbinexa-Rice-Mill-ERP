package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.GrnUpdateRequest;
import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.ReceiveGoodsRequest;
import com.orbinexa.erp.entity.GoodsReceipt;

import java.util.List;

/**
 * ISP-compliant service contract dedicated solely to Goods Receipt Notes (GRN) & Weighbridge QC.
 */
public interface GoodsReceiptService {
    List<GoodsReceipt> getGoodsReceipts(GoodsReceipt.Status status, Long supplierId, String truckNumber);
    PagedResponse<GoodsReceipt> getGoodsReceiptsPaged(int page, int size, String search, GoodsReceipt.Status status, Long supplierId, String truckNumber);
    GoodsReceipt receiveGoods(Long poId, ReceiveGoodsRequest req);
    GoodsReceipt receiveGoods(Long poId);
    GoodsReceipt updateGoodsReceipt(Long id, GrnUpdateRequest req);
    void deleteGoodsReceipt(Long id);
    void performQualityCheck(Long grnId, boolean accepted);
}

