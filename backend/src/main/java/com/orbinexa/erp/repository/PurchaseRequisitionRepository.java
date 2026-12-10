package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.PurchaseRequisition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PurchaseRequisitionRepository extends JpaRepository<PurchaseRequisition, Long> {

    @Query("SELECT pr FROM PurchaseRequisition pr " +
           "JOIN FETCH pr.material " +
           "WHERE (:status IS NULL OR pr.status = :status) " +
           "AND (:materialId IS NULL OR pr.material.id = :materialId) " +
           "ORDER BY pr.id DESC")
    List<PurchaseRequisition> findFiltered(
            @Param("status") PurchaseRequisition.Status status,
            @Param("materialId") Long materialId);

    @Query(value = "SELECT pr FROM PurchaseRequisition pr " +
                   "JOIN FETCH pr.material m " +
                   "WHERE (:status IS NULL OR pr.status = :status) " +
                   "AND (:materialId IS NULL OR m.id = :materialId) " +
                   "AND (:search IS NULL OR LOWER(pr.reqNo) LIKE LOWER(CONCAT(:search, '%')) " +
                   "     OR LOWER(m.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
                   "     OR LOWER(COALESCE(pr.note, '')) LIKE LOWER(CONCAT('%', :search, '%'))) " +
                   "ORDER BY pr.id DESC",
           countQuery = "SELECT COUNT(pr) FROM PurchaseRequisition pr JOIN pr.material m " +
                        "WHERE (:status IS NULL OR pr.status = :status) " +
                        "AND (:materialId IS NULL OR m.id = :materialId) " +
                        "AND (:search IS NULL OR LOWER(pr.reqNo) LIKE LOWER(CONCAT(:search, '%')) " +
                        "     OR LOWER(m.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
                        "     OR LOWER(COALESCE(pr.note, '')) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<PurchaseRequisition> findPaged(
            @Param("status") PurchaseRequisition.Status status,
            @Param("materialId") Long materialId,
            @Param("search") String search,
            Pageable pageable);

    long countByStatus(PurchaseRequisition.Status status);
}
