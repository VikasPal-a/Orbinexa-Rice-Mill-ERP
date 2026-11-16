package com.orbinexa.erp.repository;
import com.orbinexa.erp.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface MaterialRepository extends JpaRepository<Material, Long> { Optional<Material> findByName(String name); boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id); }
