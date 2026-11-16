package com.orbinexa.erp.repository;
import com.orbinexa.erp.entity.Party;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PartyRepository extends JpaRepository<Party, Long> { List<Party> findByPartyType(Party.PartyType type); boolean existsByPartyTypeAndCodeIgnoreCaseAndIdNot(Party.PartyType type, String code, Long id); }
