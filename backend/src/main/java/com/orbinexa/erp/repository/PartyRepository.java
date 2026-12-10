package com.orbinexa.erp.repository;

import com.orbinexa.erp.entity.Party;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PartyRepository extends JpaRepository<Party, Long> {
    List<Party> findByPartyType(Party.PartyType type);
    boolean existsByPartyTypeAndCodeIgnoreCaseAndIdNot(Party.PartyType type, String code, Long id);

    @Query("SELECT p FROM Party p " +
           "WHERE p.partyType = :type " +
           "AND (:active IS NULL OR p.active = :active) " +
           "AND (:search IS NULL OR LOWER(p.code) LIKE LOWER(CONCAT(:search, '%')) " +
           "     OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "     OR LOWER(COALESCE(p.city, '')) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "     OR LOWER(COALESCE(p.gstNumber, '')) LIKE LOWER(CONCAT(:search, '%'))) " +
           "ORDER BY p.id DESC")
    Page<Party> findPaged(
            @Param("type") Party.PartyType type,
            @Param("active") Boolean active,
            @Param("search") String search,
            Pageable pageable);
}
