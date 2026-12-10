package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.SalesInvoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface SalesInvoiceRepository extends JpaRepository<SalesInvoice, Long> {
    @Query("SELECT COALESCE(SUM(si.totalAmount), 0) FROM SalesInvoice si WHERE si.status = :status")
    BigDecimal sumTotalAmountByStatus(@Param("status") SalesInvoice.Status status);

    @Query("SELECT COALESCE(SUM(si.totalAmount - si.paidAmount), 0) FROM SalesInvoice si WHERE si.status = :status")
    BigDecimal sumPendingAmountByStatus(@Param("status") SalesInvoice.Status status);

    @Query("SELECT si FROM SalesInvoice si " +
           "JOIN FETCH si.customer " +
           "JOIN FETCH si.deliveryChallan dc " +
           "JOIN FETCH dc.salesOrder " +
           "WHERE (:status IS NULL OR si.status = :status) " +
           "AND (:paymentStatus IS NULL OR si.paymentStatus = :paymentStatus) " +
           "AND (:customerId IS NULL OR si.customer.id = :customerId) " +
           "ORDER BY si.id DESC")
    List<SalesInvoice> findFiltered(
            @Param("status") SalesInvoice.Status status,
            @Param("paymentStatus") SalesInvoice.PaymentStatus paymentStatus,
            @Param("customerId") Long customerId);

    @Query(value = "SELECT si FROM SalesInvoice si " +
                   "JOIN FETCH si.customer c " +
                   "JOIN FETCH si.deliveryChallan dc " +
                   "JOIN FETCH dc.salesOrder " +
                   "WHERE (:status IS NULL OR si.status = :status) " +
                   "AND (:paymentStatus IS NULL OR si.paymentStatus = :paymentStatus) " +
                   "AND (:customerId IS NULL OR c.id = :customerId) " +
                   "AND (:search IS NULL OR LOWER(si.invoiceNo) LIKE LOWER(CONCAT(:search, '%')) " +
                   "     OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
                   "     OR LOWER(COALESCE(si.customerGstin, '')) LIKE LOWER(CONCAT('%', :search, '%')) " +
                   "     OR LOWER(COALESCE(si.ewayBillNo, '')) LIKE LOWER(CONCAT('%', :search, '%'))) " +
                   "ORDER BY si.id DESC",
           countQuery = "SELECT COUNT(si) FROM SalesInvoice si JOIN si.customer c " +
                        "WHERE (:status IS NULL OR si.status = :status) " +
                        "AND (:paymentStatus IS NULL OR si.paymentStatus = :paymentStatus) " +
                        "AND (:customerId IS NULL OR c.id = :customerId) " +
                        "AND (:search IS NULL OR LOWER(si.invoiceNo) LIKE LOWER(CONCAT(:search, '%')) " +
                        "     OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
                        "     OR LOWER(COALESCE(si.customerGstin, '')) LIKE LOWER(CONCAT('%', :search, '%')) " +
                        "     OR LOWER(COALESCE(si.ewayBillNo, '')) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<SalesInvoice> findPaged(
            @Param("status") SalesInvoice.Status status,
            @Param("paymentStatus") SalesInvoice.PaymentStatus paymentStatus,
            @Param("customerId") Long customerId,
            @Param("search") String search,
            Pageable pageable);

    @Query("SELECT si.customer.id, si.customer.name, si.customer.gstNumber, COUNT(si), " +
           "COALESCE(SUM(si.totalAmount), 0), COALESCE(SUM(si.paidAmount), 0), " +
           "COALESCE(SUM(si.totalAmount - si.paidAmount), 0) " +
           "FROM SalesInvoice si " +
           "WHERE si.status = com.orbinexa.erp.entity.SalesInvoice.Status.POSTED " +
           "GROUP BY si.customer.id, si.customer.name, si.customer.gstNumber " +
           "ORDER BY COALESCE(SUM(si.totalAmount - si.paidAmount), 0) DESC")
    List<Object[]> getCustomerPaymentSummaryRows();
}
