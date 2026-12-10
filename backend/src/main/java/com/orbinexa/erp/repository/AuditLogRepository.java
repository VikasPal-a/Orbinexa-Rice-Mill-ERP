package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findTop80ByOrderByIdDesc();

    @Query("SELECT a FROM AuditLog a " +
           "WHERE (:search IS NULL OR LOWER(a.username) LIKE LOWER(CONCAT(:search, '%')) " +
           "     OR LOWER(a.actionDesc) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY a.id DESC")
    Page<AuditLog> findPaged(@Param("search") String search, Pageable pageable);
}
