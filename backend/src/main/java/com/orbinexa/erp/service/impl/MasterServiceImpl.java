package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Facade delegating to SRP/ISP-segregated master data services (maintaining backwards compatibility).
 */
@Service
@RequiredArgsConstructor
public class MasterServiceImpl implements MasterService {

    private final PartyMasterService partyMasterService;
    private final MaterialMasterService materialMasterService;
    private final WarehouseMasterService warehouseMasterService;
    private final UnitMasterService unitMasterService;
    private final CategoryMasterService categoryMasterService;

    @Override public List<Party> getParties(Party.PartyType type) { return partyMasterService.getParties(type); }
    @Override public PagedResponse<Party> getPartiesPaged(Party.PartyType type, int page, int size, String search, Boolean active) { return partyMasterService.getPartiesPaged(type, page, size, search, active); }
    @Override public Party saveParty(Party party) { return partyMasterService.saveParty(party); }
    @Override public void toggleParty(Long id) { partyMasterService.toggleParty(id); }

    @Override public List<Material> getMaterials() { return materialMasterService.getMaterials(); }
    @Override public PagedResponse<Material> getMaterialsPaged(int page, int size, String search, Boolean active) { return materialMasterService.getMaterialsPaged(page, size, search, active); }
    @Override public Material saveMaterial(Material material) { return materialMasterService.saveMaterial(material); }
    @Override public void toggleMaterial(Long id) { materialMasterService.toggleMaterial(id); }

    @Override public List<Warehouse> getWarehouses() { return warehouseMasterService.getWarehouses(); }
    @Override public Warehouse saveWarehouse(Warehouse warehouse) { return warehouseMasterService.saveWarehouse(warehouse); }
    @Override public void toggleWarehouse(Long id) { warehouseMasterService.toggleWarehouse(id); }

    @Override public List<Unit> getUnits() { return unitMasterService.getUnits(); }
    @Override public PagedResponse<Unit> getUnitsPaged(int page, int size, String search, Boolean active) { return unitMasterService.getUnitsPaged(page, size, search, active); }
    @Override public Unit saveUnit(Unit unit) { return unitMasterService.saveUnit(unit); }
    @Override public void toggleUnit(Long id) { unitMasterService.toggleUnit(id); }

    @Override public List<Category> getCategories() { return categoryMasterService.getCategories(); }
    @Override public PagedResponse<Category> getCategoriesPaged(int page, int size, String search, Boolean active) { return categoryMasterService.getCategoriesPaged(page, size, search, active); }
    @Override public Category saveCategory(Category category) { return categoryMasterService.saveCategory(category); }
    @Override public void toggleCategory(Long id) { categoryMasterService.toggleCategory(id); }
}
