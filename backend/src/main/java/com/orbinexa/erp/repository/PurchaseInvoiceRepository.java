package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.PurchaseInvoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PurchaseInvoiceRepository extends JpaRepository<PurchaseInvoice, Long> {

    @Query("SELECT pi FROM PurchaseInvoice pi " +
           "JOIN FETCH pi.supplier " +
           "JOIN FETCH pi.goodsReceipt grn " +
           "JOIN FETCH grn.purchaseOrder " +
           "WHERE (:status IS NULL OR pi.status = :status) " +
           "AND (:paymentStatus IS NULL OR pi.paymentStatus = :paymentStatus) " +
           "AND (:supplierId IS NULL OR pi.supplier.id = :supplierId) " +
           "ORDER BY pi.id DESC")
    List<PurchaseInvoice> findFiltered(
            @Param("status") PurchaseInvoice.Status status,
            @Param("paymentStatus") PurchaseInvoice.PaymentStatus paymentStatus,
            @Param("supplierId") Long supplierId);

    @Query(value = "SELECT pi FROM PurchaseInvoice pi " +
                   "JOIN FETCH pi.supplier s " +
                   "JOIN FETCH pi.goodsReceipt grn " +
                   "JOIN FETCH grn.purchaseOrder " +
                   "WHERE (:statuses IS NULL OR pi.status IN :statuses) " +
                   "AND (:paymentStatus IS NULL OR pi.paymentStatus = :paymentStatus) " +
                   "AND (:supplierId IS NULL OR s.id = :supplierId) " +
                   "AND (:search IS NULL OR LOWER(pi.invoiceNo) LIKE LOWER(CONCAT(:search, '%')) " +
                   "     OR LOWER(grn.grnNo) LIKE LOWER(CONCAT(:search, '%')) " +
                   "     OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%'))) " +
                   "ORDER BY pi.id DESC",
           countQuery = "SELECT COUNT(pi) FROM PurchaseInvoice pi JOIN pi.supplier s JOIN pi.goodsReceipt grn " +
                        "WHERE (:statuses IS NULL OR pi.status IN :statuses) " +
                        "AND (:paymentStatus IS NULL OR pi.paymentStatus = :paymentStatus) " +
                        "AND (:supplierId IS NULL OR s.id = :supplierId) " +
                        "AND (:search IS NULL OR LOWER(pi.invoiceNo) LIKE LOWER(CONCAT(:search, '%')) " +
                        "     OR LOWER(grn.grnNo) LIKE LOWER(CONCAT(:search, '%')) " +
                        "     OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<PurchaseInvoice> findPaged(
            @Param("statuses") List<PurchaseInvoice.Status> statuses,
            @Param("paymentStatus") PurchaseInvoice.PaymentStatus paymentStatus,
            @Param("supplierId") Long supplierId,
            @Param("search") String search,
            Pageable pageable);

    @Query("SELECT pi FROM PurchaseInvoice pi " +
           "JOIN FETCH pi.supplier " +
           "JOIN FETCH pi.goodsReceipt " +
           "WHERE pi.status IN :statuses " +
           "AND pi.paymentStatus <> com.orbinexa.erp.entity.PurchaseInvoice.PaymentStatus.PAID " +
           "ORDER BY pi.id DESC")
    List<PurchaseInvoice> findPendingPaymentInvoices(@Param("statuses") List<PurchaseInvoice.Status> statuses);

    @Query("SELECT COALESCE(SUM(pi.totalAmount), 0) FROM PurchaseInvoice pi WHERE pi.status IN :statuses")
    BigDecimal sumTotalAmountByStatusIn(@Param("statuses") List<PurchaseInvoice.Status> statuses);

    @Query("SELECT COALESCE(SUM(pi.totalAmount - pi.paidAmount), 0) FROM PurchaseInvoice pi WHERE pi.status IN :statuses")
    BigDecimal sumPendingAmountByStatusIn(@Param("statuses") List<PurchaseInvoice.Status> statuses);

    long countByStatus(PurchaseInvoice.Status status);

    @Query("SELECT pi.supplier.id, pi.supplier.name, COUNT(pi), " +
           "COALESCE(SUM(pi.totalAmount), 0), COALESCE(SUM(pi.paidAmount), 0), " +
           "COALESCE(SUM(pi.totalAmount - pi.paidAmount), 0) " +
           "FROM PurchaseInvoice pi " +
           "WHERE pi.status IN :statuses " +
           "GROUP BY pi.supplier.id, pi.supplier.name " +
           "ORDER BY COALESCE(SUM(pi.totalAmount - pi.paidAmount), 0) DESC")
    List<Object[]> getSupplierPaymentSummaryRows(@Param("statuses") List<PurchaseInvoice.Status> statuses);
}
