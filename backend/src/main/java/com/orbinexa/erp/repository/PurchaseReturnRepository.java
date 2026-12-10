package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.PurchaseReturn;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PurchaseReturnRepository extends JpaRepository<PurchaseReturn, Long> {

    List<PurchaseReturn> findByPurchaseInvoiceId(Long invoiceId);

    @Query("SELECT prt FROM PurchaseReturn prt " +
           "JOIN FETCH prt.purchaseInvoice pi " +
           "JOIN FETCH pi.supplier " +
           "JOIN FETCH prt.material " +
           "WHERE (:invoiceId IS NULL OR pi.id = :invoiceId) " +
           "AND (:materialId IS NULL OR prt.material.id = :materialId) " +
           "ORDER BY prt.id DESC")
    List<PurchaseReturn> findFiltered(
            @Param("invoiceId") Long invoiceId,
            @Param("materialId") Long materialId);

    @Query(value = "SELECT prt FROM PurchaseReturn prt " +
                   "JOIN FETCH prt.purchaseInvoice pi " +
                   "JOIN FETCH pi.supplier s " +
                   "JOIN FETCH prt.material m " +
                   "WHERE (:invoiceId IS NULL OR pi.id = :invoiceId) " +
                   "AND (:materialId IS NULL OR m.id = :materialId) " +
                   "AND (:search IS NULL OR LOWER(prt.returnNo) LIKE LOWER(CONCAT(:search, '%')) " +
                   "     OR LOWER(pi.invoiceNo) LIKE LOWER(CONCAT(:search, '%')) " +
                   "     OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
                   "     OR LOWER(m.name) LIKE LOWER(CONCAT('%', :search, '%'))) " +
                   "ORDER BY prt.id DESC",
           countQuery = "SELECT COUNT(prt) FROM PurchaseReturn prt JOIN prt.purchaseInvoice pi JOIN pi.supplier s JOIN prt.material m " +
                        "WHERE (:invoiceId IS NULL OR pi.id = :invoiceId) " +
                        "AND (:materialId IS NULL OR m.id = :materialId) " +
                        "AND (:search IS NULL OR LOWER(prt.returnNo) LIKE LOWER(CONCAT(:search, '%')) " +
                        "     OR LOWER(pi.invoiceNo) LIKE LOWER(CONCAT(:search, '%')) " +
                        "     OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
                        "     OR LOWER(m.name) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<PurchaseReturn> findPaged(
            @Param("invoiceId") Long invoiceId,
            @Param("materialId") Long materialId,
            @Param("search") String search,
            Pageable pageable);
}
