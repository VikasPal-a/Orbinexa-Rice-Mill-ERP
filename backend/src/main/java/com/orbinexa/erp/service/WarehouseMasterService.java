package com.orbinexa.erp.service;

import com.orbinexa.erp.entity.Warehouse;

import java.util.List;

/**
 * ISP-segregated service contract for Warehouse master management.
 */
public interface WarehouseMasterService {
    List<Warehouse> getWarehouses();
    Warehouse saveWarehouse(Warehouse warehouse);
    void toggleWarehouse(Long id);
}

