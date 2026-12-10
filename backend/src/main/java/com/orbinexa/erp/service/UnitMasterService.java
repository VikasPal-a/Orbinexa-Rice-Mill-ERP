package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.Unit;

import java.util.List;

/**
 * ISP-segregated service contract for Unit of Measure (UOM) master management.
 */
public interface UnitMasterService {
    List<Unit> getUnits();
    PagedResponse<Unit> getUnitsPaged(int page, int size, String search, Boolean active);
    Unit saveUnit(Unit unit);
    void toggleUnit(Long id);
}

