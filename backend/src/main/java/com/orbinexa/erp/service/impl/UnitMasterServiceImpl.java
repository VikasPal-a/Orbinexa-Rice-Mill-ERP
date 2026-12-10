package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.Unit;
import com.orbinexa.erp.repository.UnitRepository;
import com.orbinexa.erp.service.UnitMasterService;
import com.orbinexa.erp.service.impl.support.MasterCrudSupport;
import com.orbinexa.erp.util.PaginationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UnitMasterServiceImpl implements UnitMasterService {

    private final UnitRepository unitRepo;
    private final MasterCrudSupport crudSupport;

    @Override
    @Transactional(readOnly = true)
    public List<Unit> getUnits() {
        return unitRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<Unit> getUnitsPaged(int page, int size, String search, Boolean active) {
        return PagedResponse.of(unitRepo.findPaged(active, PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size)));
    }

    @Override
    @Transactional
    public Unit saveUnit(Unit unit) {
        String code = unit.getCode() == null ? null : unit.getCode().trim().toUpperCase();
        unit.setCode(code);
        crudSupport.assertUniqueCode(
                code,
                unit.getId(),
                id -> unitRepo.existsByCodeIgnoreCaseAndIdNot(code, id),
                "Unit"
        );
        if (unit.getActive() == null) {
            unit.setActive(true);
        }
        return crudSupport.saveAndAudit(unitRepo, unit, "Saved unit " + unit.getName());
    }

    @Override
    @Transactional
    public void toggleUnit(Long id) {
        crudSupport.toggleActive(unitRepo, id, "Unit", Unit::getActive, Unit::setActive, Unit::getName);
    }
}

