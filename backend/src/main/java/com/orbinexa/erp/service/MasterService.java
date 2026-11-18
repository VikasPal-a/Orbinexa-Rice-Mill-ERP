package com.orbinexa.erp.service;

import com.orbinexa.erp.entity.*;
import java.util.List;

public interface MasterService {
    List<Party> getParties(Party.PartyType type);
    Party saveParty(Party party);
    void toggleParty(Long id);

    List<Material> getMaterials();
    Material saveMaterial(Material material);
    void toggleMaterial(Long id);

    List<Warehouse> getWarehouses();
    Warehouse saveWarehouse(Warehouse warehouse);
    void toggleWarehouse(Long id);

    List<Unit> getUnits();
    Unit saveUnit(Unit unit);
    void toggleUnit(Long id);

    List<Category> getCategories();
    Category saveCategory(Category category);
    void toggleCategory(Long id);
}
