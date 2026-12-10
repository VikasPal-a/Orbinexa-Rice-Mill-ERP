package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.Party;

import java.util.List;

/**
 * ISP-segregated service contract for Supplier and Customer master management.
 */
public interface PartyMasterService {
    List<Party> getParties(Party.PartyType type);
    PagedResponse<Party> getPartiesPaged(Party.PartyType type, int page, int size, String search, Boolean active);
    Party saveParty(Party party);
    void toggleParty(Long id);
}

