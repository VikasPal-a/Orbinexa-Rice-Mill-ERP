package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    @Query("SELECT DISTINCT po FROM PurchaseOrder po " +
           "JOIN FETCH po.supplier " +
           "LEFT JOIN FETCH po.lines l " +
           "LEFT JOIN FETCH l.material " +
           "WHERE (:status IS NULL OR po.status = :status) " +
           "AND (:supplierId IS NULL OR po.supplier.id = :supplierId) " +
           "ORDER BY po.id DESC")
    List<PurchaseOrder> findFiltered(
            @Param("status") PurchaseOrder.Status status,
            @Param("supplierId") Long supplierId);

    // Step 1 of 2-step ID-First Pagination (Zero in-memory collection paging)
    @Query("SELECT po.id FROM PurchaseOrder po JOIN po.supplier s " +
           "WHERE (:status IS NULL OR po.status = :status) " +
           "AND (:supplierId IS NULL OR s.id = :supplierId) " +
           "AND (:search IS NULL OR LOWER(po.poNo) LIKE LOWER(CONCAT(:search, '%')) " +
           "     OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY po.id DESC")
    Page<Long> findPagedIds(
            @Param("status") PurchaseOrder.Status status,
            @Param("supplierId") Long supplierId,
            @Param("search") String search,
            Pageable pageable);

    // Step 2: Hydrate full entity graph for exact page IDs
    @Query("SELECT DISTINCT po FROM PurchaseOrder po " +
           "JOIN FETCH po.supplier " +
           "LEFT JOIN FETCH po.lines l " +
           "LEFT JOIN FETCH l.material " +
           "WHERE po.id IN :ids " +
           "ORDER BY po.id DESC")
    List<PurchaseOrder> findByIdInWithDetails(@Param("ids") List<Long> ids);

    long countByStatus(PurchaseOrder.Status status);
}
