package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.Party;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.repository.PartyRepository;
import com.orbinexa.erp.service.PartyMasterService;
import com.orbinexa.erp.service.impl.support.MasterCrudSupport;
import com.orbinexa.erp.util.PaginationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PartyMasterServiceImpl implements PartyMasterService {

    private final PartyRepository partyRepo;
    private final MasterCrudSupport crudSupport;

    @Override
    @Transactional(readOnly = true)
    public List<Party> getParties(Party.PartyType type) {
        return partyRepo.findByPartyType(type);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<Party> getPartiesPaged(Party.PartyType type, int page, int size, String search, Boolean active) {
        return PagedResponse.of(partyRepo.findPaged(type, active, PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size)));
    }

    @Override
    @Transactional
    public Party saveParty(Party party) {
        if (party.getPartyType() == null) {
            throw new BusinessRuleException("Party type is required");
        }
        String code = party.getCode() == null ? null : party.getCode().trim();
        party.setCode(code);
        crudSupport.assertUniqueCode(
                code,
                party.getId(),
                id -> partyRepo.existsByPartyTypeAndCodeIgnoreCaseAndIdNot(party.getPartyType(), code, id),
                "Party"
        );
        if (party.getActive() == null) {
            party.setActive(true);
        }
        return crudSupport.saveAndAudit(partyRepo, party, "Saved party " + party.getName() + " (" + party.getPartyType() + ")");
    }

    @Override
    @Transactional
    public void toggleParty(Long id) {
        crudSupport.toggleActive(partyRepo, id, "Party", Party::getActive, Party::setActive, Party::getName);
    }
}
