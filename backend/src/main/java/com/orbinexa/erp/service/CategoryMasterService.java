package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.Category;

import java.util.List;

/**
 * ISP-segregated service contract for Material Category master management.
 */
public interface CategoryMasterService {
    List<Category> getCategories();
    PagedResponse<Category> getCategoriesPaged(int page, int size, String search, Boolean active);
    Category saveCategory(Category category);
    void toggleCategory(Long id);
}

