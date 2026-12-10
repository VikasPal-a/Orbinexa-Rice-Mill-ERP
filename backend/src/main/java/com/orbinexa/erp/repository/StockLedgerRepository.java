package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.StockLedger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface StockLedgerRepository extends JpaRepository<StockLedger, Long> {

    @Query("SELECT COALESCE(SUM(s.quantityDelta), 0) FROM StockLedger s WHERE s.material.id = :materialId")
    BigDecimal getBalanceByMaterialId(@Param("materialId") Long materialId);

    @Query("SELECT s.material.id, COALESCE(SUM(s.quantityDelta), 0) FROM StockLedger s GROUP BY s.material.id")
    List<Object[]> getAllMaterialBalances();

    List<StockLedger> findByReferenceNo(String referenceNo);

    @Query("SELECT s FROM StockLedger s JOIN FETCH s.material ORDER BY s.id DESC")
    List<StockLedger> findTop30ByOrderByIdDesc();

    @Query(value = "SELECT s FROM StockLedger s JOIN FETCH s.material m " +
                   "WHERE (:transactionType IS NULL OR s.transactionType = :transactionType) " +
                   "AND (:materialId IS NULL OR m.id = :materialId) " +
                   "AND (:search IS NULL OR LOWER(s.referenceNo) LIKE LOWER(CONCAT(:search, '%')) " +
                   "     OR LOWER(m.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
                   "     OR LOWER(COALESCE(s.partyName, '')) LIKE LOWER(CONCAT('%', :search, '%')) " +
                   "     OR LOWER(COALESCE(s.vehicleNumber, '')) LIKE LOWER(CONCAT('%', :search, '%'))) " +
                   "ORDER BY s.id DESC",
           countQuery = "SELECT COUNT(s) FROM StockLedger s JOIN s.material m " +
                        "WHERE (:transactionType IS NULL OR s.transactionType = :transactionType) " +
                        "AND (:materialId IS NULL OR m.id = :materialId) " +
                        "AND (:search IS NULL OR LOWER(s.referenceNo) LIKE LOWER(CONCAT(:search, '%')) " +
                        "     OR LOWER(m.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
                        "     OR LOWER(COALESCE(s.partyName, '')) LIKE LOWER(CONCAT('%', :search, '%')) " +
                        "     OR LOWER(COALESCE(s.vehicleNumber, '')) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<StockLedger> findPaged(
            @Param("transactionType") String transactionType,
            @Param("materialId") Long materialId,
            @Param("search") String search,
            Pageable pageable);
}
