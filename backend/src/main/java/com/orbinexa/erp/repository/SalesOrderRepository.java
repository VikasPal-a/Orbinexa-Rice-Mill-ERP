package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.SalesOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {
    long countByStatus(SalesOrder.Status status);

    @Query("SELECT DISTINCT so FROM SalesOrder so " +
           "JOIN FETCH so.customer " +
           "LEFT JOIN FETCH so.lines l " +
           "LEFT JOIN FETCH l.material " +
           "WHERE (:status IS NULL OR so.status = :status) " +
           "AND (:customerId IS NULL OR so.customer.id = :customerId) " +
           "ORDER BY so.id DESC")
    List<SalesOrder> findFiltered(
            @Param("status") SalesOrder.Status status,
            @Param("customerId") Long customerId);

    @Query("SELECT so.id FROM SalesOrder so JOIN so.customer c " +
           "WHERE (:status IS NULL OR so.status = :status) " +
           "AND (:customerId IS NULL OR c.id = :customerId) " +
           "AND (:search IS NULL OR LOWER(so.soNo) LIKE LOWER(CONCAT(:search, '%')) " +
           "     OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "     OR LOWER(COALESCE(so.customerPoNo, '')) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "     OR LOWER(COALESCE(so.brokerName, '')) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY so.id DESC")
    Page<Long> findPagedIds(
            @Param("status") SalesOrder.Status status,
            @Param("customerId") Long customerId,
            @Param("search") String search,
            Pageable pageable);

    @Query("SELECT DISTINCT so FROM SalesOrder so " +
           "JOIN FETCH so.customer " +
           "LEFT JOIN FETCH so.lines l " +
           "LEFT JOIN FETCH l.material " +
           "WHERE so.id IN :ids " +
           "ORDER BY so.id DESC")
    List<SalesOrder> findByIdInWithDetails(@Param("ids") List<Long> ids);
}
