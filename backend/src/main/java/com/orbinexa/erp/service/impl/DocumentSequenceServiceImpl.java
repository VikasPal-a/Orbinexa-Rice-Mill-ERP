package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.entity.DocumentCounter;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.repository.DocumentCounterRepository;
import com.orbinexa.erp.service.DocumentSequenceService;
import com.orbinexa.erp.util.IndianFinancialYearUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentSequenceServiceImpl implements DocumentSequenceService {

    private final DocumentCounterRepository counterRepository;

    @Value("${app.erp.default-branch:M01}")
    private String defaultBranch;

    private static final int SEQUENCE_PADDING_DIGITS = 5; // Yields 5 digits: 00001 to 99999

    @Override
    @Transactional(
        propagation = Propagation.REQUIRES_NEW,
        isolation = Isolation.READ_COMMITTED
    )
    public String generateNextNumber(String docType, String branchCode, LocalDate transactionDate) {
        if (docType == null || docType.isBlank()) {
            throw new IllegalArgumentException("Document type (docType) cannot be null or blank");
        }

        final String cleanDocType = docType.trim().toUpperCase();
        final String cleanBranch = (branchCode != null && !branchCode.isBlank()) 
                ? branchCode.trim().toUpperCase() 
                : defaultBranch.trim().toUpperCase();
        final String fy = IndianFinancialYearUtil.getFinancialYear(transactionDate != null ? transactionDate : LocalDate.now());

        // 1. Acquire exclusive row lock (SELECT ... FOR UPDATE)
        Optional<DocumentCounter> counterOpt = counterRepository.findForUpdate(cleanDocType, fy, cleanBranch);

        DocumentCounter counter;
        if (counterOpt.isPresent()) {
            counter = counterOpt.get();
        } else {
            // 2. First Initialization or Yearly Reset: row does not exist yet for this FY and branch
            counter = initializeCounterForYearAndBranch(cleanDocType, fy, cleanBranch);
        }

        // 3. Atomically increment sequence counter
        long nextVal = counter.getLastNumber() + 1;
        counter.setLastNumber(nextVal);
        counterRepository.saveAndFlush(counter);

        // 4. Format: {DOC_TYPE}/{FINANCIAL_YEAR}/{BRANCH_CODE}/{00001}
        String formattedSequence = String.format("%0" + SEQUENCE_PADDING_DIGITS + "d", nextVal);
        String finalDocumentCode = String.format("%s/%s/%s/%s", cleanDocType, fy, cleanBranch, formattedSequence);

        log.debug("Allocated document sequence code: {}", finalDocumentCode);
        return finalDocumentCode;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.READ_COMMITTED)
    public String generateNextNumber(String docType, String branchCode) {
        return generateNextNumber(docType, branchCode, LocalDate.now());
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.READ_COMMITTED)
    public String generateNextNumber(String docType) {
        return generateNextNumber(docType, defaultBranch, LocalDate.now());
    }

    /**
     * Concurrency-safe initialization handling simultaneous thread insertion on new FY or first run.
     */
    private DocumentCounter initializeCounterForYearAndBranch(String docType, String fy, String branch) {
        try {
            log.info("Initializing new document counter: docType={}, FY={}, branch={}", docType, fy, branch);
            DocumentCounter newCounter = DocumentCounter.builder()
                .docType(docType)
                .financialYear(fy)
                .branchCode(branch)
                .lastNumber(0L)
                .build();
            return counterRepository.saveAndFlush(newCounter);
        } catch (DataIntegrityViolationException ex) {
            // A concurrent thread just inserted the initial row at the same millisecond.
            log.warn("Counter row already initialized concurrently for {}/{}/{}. Re-acquiring lock...", docType, fy, branch);
            return counterRepository.findForUpdate(docType, fy, branch)
                .orElseThrow(() -> new BusinessRuleException("Failed to acquire lock on newly initialized counter for " + docType));
        }
    }
}

