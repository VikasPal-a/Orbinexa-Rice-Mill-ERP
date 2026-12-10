package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.Material;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    Optional<Material> findByName(String name);
    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    @Query("SELECT m FROM Material m " +
           "WHERE (:active IS NULL OR m.active = :active) " +
           "AND (:search IS NULL OR LOWER(m.code) LIKE LOWER(CONCAT(:search, '%')) " +
           "     OR LOWER(m.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "     OR LOWER(COALESCE(m.category, '')) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY m.id DESC")
    Page<Material> findPaged(
            @Param("active") Boolean active,
            @Param("search") String search,
            Pageable pageable);
}
