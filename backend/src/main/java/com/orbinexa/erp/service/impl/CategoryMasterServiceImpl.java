package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.Category;
import com.orbinexa.erp.repository.CategoryRepository;
import com.orbinexa.erp.service.CategoryMasterService;
import com.orbinexa.erp.service.impl.support.MasterCrudSupport;
import com.orbinexa.erp.util.PaginationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryMasterServiceImpl implements CategoryMasterService {

    private final CategoryRepository categoryRepo;
    private final MasterCrudSupport crudSupport;

    @Override
    @Transactional(readOnly = true)
    public List<Category> getCategories() {
        return categoryRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<Category> getCategoriesPaged(int page, int size, String search, Boolean active) {
        return PagedResponse.of(categoryRepo.findPaged(active, PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size)));
    }

    @Override
    @Transactional
    public Category saveCategory(Category category) {
        String code = category.getCode() == null ? null : category.getCode().trim().toUpperCase();
        category.setCode(code);
        crudSupport.assertUniqueCode(
                code,
                category.getId(),
                id -> categoryRepo.existsByCodeIgnoreCaseAndIdNot(code, id),
                "Category"
        );
        if (category.getActive() == null) {
            category.setActive(true);
        }
        return crudSupport.saveAndAudit(categoryRepo, category, "Saved category " + category.getName());
    }

    @Override
    @Transactional
    public void toggleCategory(Long id) {
        crudSupport.toggleActive(categoryRepo, id, "Category", Category::getActive, Category::setActive, Category::getName);
    }
}

