package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.DeliveryChallan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DeliveryChallanRepository extends JpaRepository<DeliveryChallan, Long> {
    boolean existsBySalesOrderId(Long salesOrderId);

    @Query("SELECT DISTINCT dc FROM DeliveryChallan dc " +
           "JOIN FETCH dc.salesOrder so " +
           "JOIN FETCH so.customer " +
           "LEFT JOIN FETCH dc.lines l " +
           "LEFT JOIN FETCH l.material " +
           "WHERE (:status IS NULL OR dc.status = :status) " +
           "AND (:customerId IS NULL OR so.customer.id = :customerId) " +
           "AND (:vehicleNumber IS NULL OR LOWER(dc.vehicleNumber) LIKE LOWER(CONCAT('%', :vehicleNumber, '%'))) " +
           "ORDER BY dc.id DESC")
    List<DeliveryChallan> findFiltered(
            @Param("status") DeliveryChallan.Status status,
            @Param("customerId") Long customerId,
            @Param("vehicleNumber") String vehicleNumber);

    @Query("SELECT dc.id FROM DeliveryChallan dc JOIN dc.salesOrder so JOIN so.customer c " +
           "WHERE (:status IS NULL OR dc.status = :status) " +
           "AND (:customerId IS NULL OR c.id = :customerId) " +
           "AND (:search IS NULL OR LOWER(dc.dcNo) LIKE LOWER(CONCAT(:search, '%')) " +
           "     OR LOWER(so.soNo) LIKE LOWER(CONCAT(:search, '%')) " +
           "     OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "     OR LOWER(COALESCE(dc.vehicleNumber, '')) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "     OR LOWER(COALESCE(dc.ewayBillNo, '')) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY dc.id DESC")
    Page<Long> findPagedIds(
            @Param("status") DeliveryChallan.Status status,
            @Param("customerId") Long customerId,
            @Param("search") String search,
            Pageable pageable);

    @Query("SELECT DISTINCT dc FROM DeliveryChallan dc " +
           "JOIN FETCH dc.salesOrder so " +
           "JOIN FETCH so.customer " +
           "LEFT JOIN FETCH dc.lines l " +
           "LEFT JOIN FETCH l.material " +
           "WHERE dc.id IN :ids " +
           "ORDER BY dc.id DESC")
    List<DeliveryChallan> findByIdInWithDetails(@Param("ids") List<Long> ids);
}
