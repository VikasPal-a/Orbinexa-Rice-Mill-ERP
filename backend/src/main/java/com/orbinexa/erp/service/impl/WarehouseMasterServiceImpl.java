package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.entity.Warehouse;
import com.orbinexa.erp.repository.WarehouseRepository;
import com.orbinexa.erp.service.WarehouseMasterService;
import com.orbinexa.erp.service.impl.support.MasterCrudSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WarehouseMasterServiceImpl implements WarehouseMasterService {

    private final WarehouseRepository warehouseRepo;
    private final MasterCrudSupport crudSupport;

    @Override
    @Transactional(readOnly = true)
    public List<Warehouse> getWarehouses() {
        return warehouseRepo.findAll();
    }

    @Override
    @Transactional
    public Warehouse saveWarehouse(Warehouse warehouse) {
        String code = warehouse.getCode() == null ? null : warehouse.getCode().trim();
        warehouse.setCode(code);
        crudSupport.assertUniqueCode(
                code,
                warehouse.getId(),
                id -> warehouseRepo.existsByCodeIgnoreCaseAndIdNot(code, id),
                "Warehouse"
        );
        if (warehouse.getActive() == null) {
            warehouse.setActive(true);
        }
        return crudSupport.saveAndAudit(warehouseRepo, warehouse, "Saved warehouse " + warehouse.getName());
    }

    @Override
    @Transactional
    public void toggleWarehouse(Long id) {
        crudSupport.toggleActive(warehouseRepo, id, "Warehouse", Warehouse::getActive, Warehouse::setActive, Warehouse::getName);
    }
}

