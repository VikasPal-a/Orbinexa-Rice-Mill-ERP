package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.ProductionOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductionOrderRepository extends JpaRepository<ProductionOrder, Long> {

    @Query("SELECT p FROM ProductionOrder p " +
           "WHERE (:status IS NULL OR p.status = :status) " +
           "AND (:search IS NULL OR LOWER(p.prodNo) LIKE LOWER(CONCAT(:search, '%'))) " +
           "ORDER BY p.id DESC")
    Page<ProductionOrder> findPaged(
            @Param("status") ProductionOrder.Status status,
            @Param("search") String search,
            Pageable pageable);
}
