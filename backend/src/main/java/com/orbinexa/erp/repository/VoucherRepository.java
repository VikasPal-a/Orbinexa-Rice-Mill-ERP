package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.Voucher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VoucherRepository extends JpaRepository<Voucher, Long> {
    @Query("SELECT v FROM Voucher v JOIN FETCH v.party ORDER BY v.id DESC")
    List<Voucher> findAllOrdered();

    @Query(value = "SELECT v FROM Voucher v JOIN FETCH v.party p " +
                   "WHERE (:voucherType IS NULL OR v.voucherType = :voucherType) " +
                   "AND (:status IS NULL OR v.status = :status) " +
                   "AND (:search IS NULL OR LOWER(v.voucherNo) LIKE LOWER(CONCAT(:search, '%')) " +
                   "     OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))) " +
                   "ORDER BY v.id DESC",
           countQuery = "SELECT COUNT(v) FROM Voucher v JOIN v.party p " +
                        "WHERE (:voucherType IS NULL OR v.voucherType = :voucherType) " +
                        "AND (:status IS NULL OR v.status = :status) " +
                        "AND (:search IS NULL OR LOWER(v.voucherNo) LIKE LOWER(CONCAT(:search, '%')) " +
                        "     OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Voucher> findPaged(
            @Param("voucherType") Voucher.VoucherType voucherType,
            @Param("status") Voucher.Status status,
            @Param("search") String search,
            Pageable pageable);
}
