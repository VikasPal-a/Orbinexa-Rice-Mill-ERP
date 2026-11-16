package com.orbinexa.erp.repository;
import com.orbinexa.erp.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> { boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id); }
