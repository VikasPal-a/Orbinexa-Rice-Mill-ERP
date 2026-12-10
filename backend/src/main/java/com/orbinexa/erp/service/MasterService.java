package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.*;
import java.util.List;

public interface MasterService {
    List<Party> getParties(Party.PartyType type);
    PagedResponse<Party> getPartiesPaged(Party.PartyType type, int page, int size, String search, Boolean active);
    Party saveParty(Party party);
    void toggleParty(Long id);

    List<Material> getMaterials();
    PagedResponse<Material> getMaterialsPaged(int page, int size, String search, Boolean active);
    Material saveMaterial(Material material);
    void toggleMaterial(Long id);

    List<Warehouse> getWarehouses();
    Warehouse saveWarehouse(Warehouse warehouse);
    void toggleWarehouse(Long id);

    List<Unit> getUnits();
    PagedResponse<Unit> getUnitsPaged(int page, int size, String search, Boolean active);
    Unit saveUnit(Unit unit);
    void toggleUnit(Long id);

    List<Category> getCategories();
    PagedResponse<Category> getCategoriesPaged(int page, int size, String search, Boolean active);
    Category saveCategory(Category category);
    void toggleCategory(Long id);
}
