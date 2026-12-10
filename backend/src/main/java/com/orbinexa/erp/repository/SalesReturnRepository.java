package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.SalesReturn;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SalesReturnRepository extends JpaRepository<SalesReturn, Long> {
    List<SalesReturn> findBySalesInvoiceId(Long invoiceId);

    @Query("SELECT srt FROM SalesReturn srt " +
           "JOIN FETCH srt.salesInvoice si " +
           "JOIN FETCH si.customer " +
           "JOIN FETCH srt.material " +
           "ORDER BY srt.id DESC")
    List<SalesReturn> findAllOrdered();

    @Query(value = "SELECT srt FROM SalesReturn srt " +
                   "JOIN FETCH srt.salesInvoice si " +
                   "JOIN FETCH si.customer c " +
                   "JOIN FETCH srt.material m " +
                   "WHERE (:search IS NULL OR LOWER(srt.returnNo) LIKE LOWER(CONCAT(:search, '%')) " +
                   "     OR LOWER(si.invoiceNo) LIKE LOWER(CONCAT(:search, '%')) " +
                   "     OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
                   "     OR LOWER(m.name) LIKE LOWER(CONCAT('%', :search, '%'))) " +
                   "ORDER BY srt.id DESC",
           countQuery = "SELECT COUNT(srt) FROM SalesReturn srt JOIN srt.salesInvoice si JOIN si.customer c JOIN srt.material m " +
                        "WHERE (:search IS NULL OR LOWER(srt.returnNo) LIKE LOWER(CONCAT(:search, '%')) " +
                        "     OR LOWER(si.invoiceNo) LIKE LOWER(CONCAT(:search, '%')) " +
                        "     OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
                        "     OR LOWER(m.name) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<SalesReturn> findPaged(@Param("search") String search, Pageable pageable);
}
