package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByName(String name);
    Optional<Category> findByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    @Query("SELECT c FROM Category c " +
           "WHERE (:active IS NULL OR c.active = :active) " +
           "AND (:search IS NULL OR LOWER(c.code) LIKE LOWER(CONCAT(:search, '%')) " +
           "     OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY c.id DESC")
    Page<Category> findPaged(
            @Param("active") Boolean active,
            @Param("search") String search,
            Pageable pageable);
}
