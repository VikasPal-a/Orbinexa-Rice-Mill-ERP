package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.Material;
import com.orbinexa.erp.repository.MaterialRepository;
import com.orbinexa.erp.service.MaterialMasterService;
import com.orbinexa.erp.service.impl.support.MasterCrudSupport;
import com.orbinexa.erp.util.PaginationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MaterialMasterServiceImpl implements MaterialMasterService {

    private final MaterialRepository materialRepo;
    private final MasterCrudSupport crudSupport;

    @Override
    @Transactional(readOnly = true)
    public List<Material> getMaterials() {
        return materialRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<Material> getMaterialsPaged(int page, int size, String search, Boolean active) {
        return PagedResponse.of(materialRepo.findPaged(active, PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size)));
    }

    @Override
    @Transactional
    public Material saveMaterial(Material material) {
        String code = material.getCode() == null ? null : material.getCode().trim();
        material.setCode(code);
        crudSupport.assertUniqueCode(
                code,
                material.getId(),
                id -> materialRepo.existsByCodeIgnoreCaseAndIdNot(code, id),
                "Material"
        );
        if (material.getActive() == null) {
            material.setActive(true);
        }
        if (material.getStandardRate() == null) {
            material.setStandardRate(BigDecimal.ZERO);
        }
        return crudSupport.saveAndAudit(materialRepo, material, "Saved material " + material.getName());
    }

    @Override
    @Transactional
    public void toggleMaterial(Long id) {
        crudSupport.toggleActive(materialRepo, id, "Material", Material::getActive, Material::setActive, Material::getName);
    }
}

