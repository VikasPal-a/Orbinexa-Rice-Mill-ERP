package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.DeliveryDispatchRequest;
import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.DeliveryChallan;

import java.util.List;

/**
 * ISP-segregated service contract for Delivery Challan & Dispatch (O2C).
 */
public interface DeliveryChallanService {
    List<DeliveryChallan> getDeliveryChallans(DeliveryChallan.Status status, Long customerId, String vehicleNumber);
    PagedResponse<DeliveryChallan> getDeliveryChallansPaged(int page, int size, String search, DeliveryChallan.Status status, Long customerId);
    DeliveryChallan deliverSalesOrder(Long soId, DeliveryDispatchRequest req);
    DeliveryChallan deliverSalesOrder(Long soId);
}

