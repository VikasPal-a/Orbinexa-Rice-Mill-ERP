package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.exceptions.*;
import com.orbinexa.erp.repository.*;
import com.orbinexa.erp.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MasterServiceImpl implements MasterService {
    private final PartyRepository partyRepo;
    private final MaterialRepository materialRepo;
    private final WarehouseRepository warehouseRepo;
    private final UnitRepository unitRepo;
    private final CategoryRepository categoryRepo;
    private final AuditService auditService;

    @Override public List<Party> getParties(Party.PartyType type) { return partyRepo.findByPartyType(type); }
    @Override @Transactional public Party saveParty(Party party) {
        long checkId = party.getId() == null ? -1L : party.getId();
        if (partyRepo.existsByPartyTypeAndCodeIgnoreCaseAndIdNot(party.getPartyType(), party.getCode().trim(), checkId)) throw new BusinessRuleException("Code already exists");
        if (party.getActive() == null) party.setActive(true);
        Party saved = partyRepo.save(party);
        auditService.log((party.getId() == null ? "Created " : "Updated ") + party.getPartyType() + " " + saved.getCode());
        return saved;
    }
    @Override @Transactional public void toggleParty(Long id) {
        Party p = partyRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Party not found"));
        p.setActive(!Boolean.TRUE.equals(p.getActive()));
        partyRepo.save(p);
        auditService.log((Boolean.TRUE.equals(p.getActive()) ? "Activated " : "Deactivated ") + p.getPartyType() + " " + p.getCode());
    }

    @Override public List<Material> getMaterials() { return materialRepo.findAll(); }
    @Override @Transactional public Material saveMaterial(Material m) {
        long checkId = m.getId() == null ? -1L : m.getId();
        if (materialRepo.existsByCodeIgnoreCaseAndIdNot(m.getCode().trim(), checkId)) throw new BusinessRuleException("Code already exists");
        if (m.getActive() == null) m.setActive(true);
        Material saved = materialRepo.save(m);
        auditService.log((m.getId() == null ? "Created " : "Updated ") + "Material " + saved.getCode());
        return saved;
    }
    @Override @Transactional public void toggleMaterial(Long id) {
        Material m = materialRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Material not found"));
        m.setActive(!Boolean.TRUE.equals(m.getActive()));
        materialRepo.save(m);
        auditService.log((Boolean.TRUE.equals(m.getActive()) ? "Activated " : "Deactivated ") + "Material " + m.getCode());
    }

    @Override public List<Warehouse> getWarehouses() { return warehouseRepo.findAll(); }
    @Override @Transactional public Warehouse saveWarehouse(Warehouse w) {
        long checkId = w.getId() == null ? -1L : w.getId();
        if (warehouseRepo.existsByCodeIgnoreCaseAndIdNot(w.getCode().trim(), checkId)) throw new BusinessRuleException("Code already exists");
        if (w.getActive() == null) w.setActive(true);
        return warehouseRepo.save(w);
    }
    @Override @Transactional public void toggleWarehouse(Long id) {
        Warehouse w = warehouseRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));
        w.setActive(!Boolean.TRUE.equals(w.getActive()));
        warehouseRepo.save(w);
    }

    @Override public List<Unit> getUnits() { return unitRepo.findAll(); }
    @Override @Transactional public Unit saveUnit(Unit u) {
        long checkId = u.getId() == null ? -1L : u.getId();
        if (unitRepo.existsByCodeIgnoreCaseAndIdNot(u.getCode().trim(), checkId)) throw new BusinessRuleException("Unit code already exists");
        if (u.getActive() == null) u.setActive(true);
        Unit saved = unitRepo.save(u);
        auditService.log((u.getId() == null ? "Created " : "Updated ") + "Unit " + saved.getCode());
        return saved;
    }
    @Override @Transactional public void toggleUnit(Long id) {
        Unit u = unitRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Unit not found"));
        u.setActive(!Boolean.TRUE.equals(u.getActive()));
        unitRepo.save(u);
        auditService.log((Boolean.TRUE.equals(u.getActive()) ? "Activated " : "Deactivated ") + "Unit " + u.getCode());
    }

    @Override public List<Category> getCategories() { return categoryRepo.findAll(); }
    @Override @Transactional public Category saveCategory(Category c) {
        long checkId = c.getId() == null ? -1L : c.getId();
        if (categoryRepo.existsByCodeIgnoreCaseAndIdNot(c.getCode().trim(), checkId)) throw new BusinessRuleException("Category code already exists");
        if (c.getActive() == null) c.setActive(true);
        Category saved = categoryRepo.save(c);
        auditService.log((c.getId() == null ? "Created " : "Updated ") + "Category " + saved.getCode());
        return saved;
    }
    @Override @Transactional public void toggleCategory(Long id) {
        Category c = categoryRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        c.setActive(!Boolean.TRUE.equals(c.getActive()));
        categoryRepo.save(c);
        auditService.log((Boolean.TRUE.equals(c.getActive()) ? "Activated " : "Deactivated ") + "Category " + c.getCode());
    }
}
