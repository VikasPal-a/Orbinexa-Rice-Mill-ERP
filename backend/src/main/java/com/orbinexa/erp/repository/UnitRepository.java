package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.Unit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UnitRepository extends JpaRepository<Unit, Long> {
    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    @Query("SELECT u FROM Unit u " +
           "WHERE (:active IS NULL OR u.active = :active) " +
           "AND (:search IS NULL OR LOWER(u.code) LIKE LOWER(CONCAT(:search, '%')) " +
           "     OR LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY u.id DESC")
    Page<Unit> findPaged(
            @Param("active") Boolean active,
            @Param("search") String search,
            Pageable pageable);
}
