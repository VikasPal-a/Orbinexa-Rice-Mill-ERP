package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.ManualJournalRequest;
import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.JournalEntry;
import com.orbinexa.erp.entity.JournalEntryLine;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.exceptions.ResourceNotFoundException;
import com.orbinexa.erp.repository.JournalEntryRepository;
import com.orbinexa.erp.service.AccountingService.JournalLineSpec;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.service.JournalService;
import com.orbinexa.erp.util.PaginationUtil;
import com.orbinexa.erp.util.SequenceGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class JournalServiceImpl implements JournalService {

    private final JournalEntryRepository journalRepo;
    private final SequenceGeneratorUtil seqUtil;
    private final AuditService auditService;

    @Override
    @Transactional
    public void postJournal(String sourceType, Long sourceId, List<JournalLineSpec> specs) {
        BigDecimal totalDebit = specs.stream().map(JournalLineSpec::debit).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCredit = specs.stream().map(JournalLineSpec::credit).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new BusinessRuleException("Journal not balanced: debit " + totalDebit + " credit " + totalCredit);
        }

        JournalEntry entry = JournalEntry.builder()
                .jvNo(seqUtil.nextNumber("JV"))
                .sourceType(sourceType)
                .sourceId(sourceId)
                .status(JournalEntry.Status.POSTED)
                .entryDate(LocalDate.now())
                .build();

        for (JournalLineSpec s : specs) {
            entry.getLines().add(JournalEntryLine.builder()
                    .journalEntry(entry)
                    .accountCode(s.accountCode())
                    .debit(s.debit())
                    .credit(s.credit())
                    .partyType(s.partyType())
                    .partyId(s.partyId())
                    .build());
        }
        journalRepo.save(entry);
    }

    @Override
    @Transactional
    public void reverseJournal(String sourceType, Long sourceId) {
        JournalEntry original = journalRepo.findBySourceTypeAndSourceIdAndStatus(sourceType, sourceId, JournalEntry.Status.POSTED)
                .orElseThrow(() -> new ResourceNotFoundException("Posted journal not found for reversal"));

        JournalEntry reversal = JournalEntry.builder()
                .jvNo(seqUtil.nextNumber("JV"))
                .sourceType(sourceType)
                .sourceId(sourceId)
                .status(JournalEntry.Status.REVERSAL)
                .entryDate(LocalDate.now())
                .build();

        for (JournalEntryLine l : original.getLines()) {
            reversal.getLines().add(JournalEntryLine.builder()
                    .journalEntry(reversal)
                    .accountCode(l.getAccountCode())
                    .debit(l.getCredit())
                    .credit(l.getDebit())
                    .partyType(l.getPartyType())
                    .partyId(l.getPartyId())
                    .build());
        }
        original.setStatus(JournalEntry.Status.REVERSED);
        journalRepo.save(original);
        journalRepo.save(reversal);
    }

    @Override
    @Transactional
    public void createManualJournal(ManualJournalRequest req) {
        if (Objects.equals(req.getDebitAccount(), req.getCreditAccount())) {
            throw new BusinessRuleException("Debit and credit accounts must be different");
        }
        postJournal("MANUAL", System.currentTimeMillis(), List.of(
                new JournalLineSpec(req.getDebitAccount(), req.getAmount(), BigDecimal.ZERO, null, null),
                new JournalLineSpec(req.getCreditAccount(), BigDecimal.ZERO, req.getAmount(), null, null)
        ));
        auditService.log("Manual journal " + req.getAmount());
    }

    @Override
    @Transactional(readOnly = true)
    public List<JournalEntry> getAllJournals() {
        return journalRepo.findAllWithLines();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<JournalEntry> getJournalsPaged(int page, int size, String search, JournalEntry.Status status) {
        Page<Long> idPage = journalRepo.findPagedIds(status, PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size));
        List<JournalEntry> items = idPage.isEmpty() ? Collections.emptyList() : journalRepo.findByIdInWithLines(idPage.getContent());
        return PagedResponse.of(idPage, items);
    }
}

