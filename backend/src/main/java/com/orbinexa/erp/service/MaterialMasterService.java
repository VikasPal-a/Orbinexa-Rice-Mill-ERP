package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.Material;

import java.util.List;

/**
 * ISP-segregated service contract for Material item master management.
 */
public interface MaterialMasterService {
    List<Material> getMaterials();
    PagedResponse<Material> getMaterialsPaged(int page, int size, String search, Boolean active);
    Material saveMaterial(Material material);
    void toggleMaterial(Long id);
}

