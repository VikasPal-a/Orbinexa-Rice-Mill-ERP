package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.GoodsReceipt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GoodsReceiptRepository extends JpaRepository<GoodsReceipt, Long> {

    boolean existsByPurchaseOrderId(Long purchaseOrderId);

    long countByStatus(GoodsReceipt.Status status);

    @Query("SELECT DISTINCT g FROM GoodsReceipt g " +
           "JOIN FETCH g.purchaseOrder po " +
           "JOIN FETCH po.supplier " +
           "LEFT JOIN FETCH g.lines l " +
           "LEFT JOIN FETCH l.material " +
           "WHERE (:status IS NULL OR g.status = :status) " +
           "AND (:supplierId IS NULL OR po.supplier.id = :supplierId) " +
           "AND (:truckNumber IS NULL OR LOWER(g.truckNumber) LIKE LOWER(CONCAT('%', :truckNumber, '%'))) " +
           "ORDER BY g.id DESC")
    List<GoodsReceipt> findFiltered(
            @Param("status") GoodsReceipt.Status status,
            @Param("supplierId") Long supplierId,
            @Param("truckNumber") String truckNumber);

    @Query("SELECT g.id FROM GoodsReceipt g JOIN g.purchaseOrder po JOIN po.supplier s " +
           "WHERE (:status IS NULL OR g.status = :status) " +
           "AND (:supplierId IS NULL OR s.id = :supplierId) " +
           "AND (:truckNumber IS NULL OR LOWER(COALESCE(g.truckNumber, '')) LIKE LOWER(CONCAT('%', :truckNumber, '%'))) " +
           "AND (:search IS NULL OR LOWER(g.grnNo) LIKE LOWER(CONCAT(:search, '%')) " +
           "     OR LOWER(po.poNo) LIKE LOWER(CONCAT(:search, '%')) " +
           "     OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "     OR LOWER(COALESCE(g.truckNumber, '')) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY g.id DESC")
    Page<Long> findPagedIds(
            @Param("status") GoodsReceipt.Status status,
            @Param("supplierId") Long supplierId,
            @Param("truckNumber") String truckNumber,
            @Param("search") String search,
            Pageable pageable);

    @Query("SELECT DISTINCT g FROM GoodsReceipt g " +
           "JOIN FETCH g.purchaseOrder po " +
           "JOIN FETCH po.supplier " +
           "LEFT JOIN FETCH g.lines l " +
           "LEFT JOIN FETCH l.material " +
           "WHERE g.id IN :ids " +
           "ORDER BY g.id DESC")
    List<GoodsReceipt> findByIdInWithDetails(@Param("ids") List<Long> ids);
}
