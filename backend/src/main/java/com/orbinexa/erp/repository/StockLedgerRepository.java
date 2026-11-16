package com.orbinexa.erp.repository;
import com.orbinexa.erp.entity.StockLedger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;
public interface StockLedgerRepository extends JpaRepository<StockLedger, Long> {
 @Query("SELECT COALESCE(SUM(s.quantityDelta), 0) FROM StockLedger s WHERE s.material.id = :materialId")
 BigDecimal getBalanceByMaterialId(Long materialId);
 List<StockLedger> findByReferenceNo(String referenceNo);
 List<StockLedger> findTop30ByOrderByIdDesc();
}
