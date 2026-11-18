package com.orbinexa.erp.controller;

import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.service.MasterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/masters")
@RequiredArgsConstructor
public class MasterController {
    private final MasterService masterService;

    @GetMapping("/parties/{type}")
    public List<Party> getParties(@PathVariable Party.PartyType type) {
        return masterService.getParties(type);
    }

    @PostMapping("/parties")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public Party saveParty(@RequestBody Party party) {
        return masterService.saveParty(party);
    }

    @PatchMapping("/parties/{id}/toggle")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public ResponseEntity<Void> toggleParty(@PathVariable Long id) {
        masterService.toggleParty(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/materials")
    public List<Material> getMaterials() {
        return masterService.getMaterials();
    }

    @PostMapping("/materials")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public Material saveMaterial(@RequestBody Material m) {
        return masterService.saveMaterial(m);
    }

    @PatchMapping("/materials/{id}/toggle")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public ResponseEntity<Void> toggleMaterial(@PathVariable Long id) {
        masterService.toggleMaterial(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/units")
    public List<Unit> getUnits() {
        return masterService.getUnits();
    }

    @PostMapping("/units")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public Unit saveUnit(@RequestBody Unit u) {
        return masterService.saveUnit(u);
    }

    @PatchMapping("/units/{id}/toggle")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public ResponseEntity<Void> toggleUnit(@PathVariable Long id) {
        masterService.toggleUnit(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/categories")
    public List<Category> getCategories() {
        return masterService.getCategories();
    }

    @PostMapping("/categories")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public Category saveCategory(@RequestBody Category c) {
        return masterService.saveCategory(c);
    }

    @PatchMapping("/categories/{id}/toggle")
    @PreAuthorize("hasAuthority('PERM_MAS')")
    public ResponseEntity<Void> toggleCategory(@PathVariable Long id) {
        masterService.toggleCategory(id);
        return ResponseEntity.ok().build();
    }
}
