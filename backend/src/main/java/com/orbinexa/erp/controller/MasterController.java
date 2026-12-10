package com.orbinexa.erp.controller;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.service.CategoryMasterService;
import com.orbinexa.erp.service.MaterialMasterService;
import com.orbinexa.erp.service.PartyMasterService;
import com.orbinexa.erp.service.UnitMasterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/masters")
@RequiredArgsConstructor
public class MasterController {
    private final PartyMasterService partyService;
    private final MaterialMasterService materialService;
    private final UnitMasterService unitService;
    private final CategoryMasterService categoryService;

    @GetMapping("/parties/{type}")
    public List<Party> getParties(@PathVariable Party.PartyType type) {
        return partyService.getParties(type);
    }

    @GetMapping("/parties/{type}/paged")
    public PagedResponse<Party> getPartiesPaged(
            @PathVariable Party.PartyType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active) {
        return partyService.getPartiesPaged(type, page, size, search, active);
    }

    @PostMapping("/parties")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public Party saveParty(@RequestBody Party party) {
        return partyService.saveParty(party);
    }

    @PatchMapping("/parties/{id}/toggle")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public ResponseEntity<Void> toggleParty(@PathVariable Long id) {
        partyService.toggleParty(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/materials")
    public List<Material> getMaterials() {
        return materialService.getMaterials();
    }

    @GetMapping("/materials/paged")
    public PagedResponse<Material> getMaterialsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active) {
        return materialService.getMaterialsPaged(page, size, search, active);
    }

    @PostMapping("/materials")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public Material saveMaterial(@RequestBody Material m) {
        return materialService.saveMaterial(m);
    }

    @PatchMapping("/materials/{id}/toggle")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public ResponseEntity<Void> toggleMaterial(@PathVariable Long id) {
        materialService.toggleMaterial(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/units")
    public List<Unit> getUnits() {
        return unitService.getUnits();
    }

    @GetMapping("/units/paged")
    public PagedResponse<Unit> getUnitsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active) {
        return unitService.getUnitsPaged(page, size, search, active);
    }

    @PostMapping("/units")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public Unit saveUnit(@RequestBody Unit u) {
        return unitService.saveUnit(u);
    }

    @PatchMapping("/units/{id}/toggle")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public ResponseEntity<Void> toggleUnit(@PathVariable Long id) {
        unitService.toggleUnit(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/categories")
    public List<Category> getCategories() {
        return categoryService.getCategories();
    }

    @GetMapping("/categories/paged")
    public PagedResponse<Category> getCategoriesPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active) {
        return categoryService.getCategoriesPaged(page, size, search, active);
    }

    @PostMapping("/categories")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public Category saveCategory(@RequestBody Category c) {
        return categoryService.saveCategory(c);
    }

    @PatchMapping("/categories/{id}/toggle")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public ResponseEntity<Void> toggleCategory(@PathVariable Long id) {
        categoryService.toggleCategory(id);
        return ResponseEntity.ok().build();
    }
}
