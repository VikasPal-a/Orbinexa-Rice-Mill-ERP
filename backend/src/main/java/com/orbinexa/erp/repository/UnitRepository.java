package com.orbinexa.erp.repository;
import com.orbinexa.erp.entity.Unit;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UnitRepository extends JpaRepository<Unit, Long> { boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id); }
