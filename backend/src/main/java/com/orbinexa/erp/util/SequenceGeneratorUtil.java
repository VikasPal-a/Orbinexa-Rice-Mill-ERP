package com.orbinexa.erp.util;

import com.orbinexa.erp.service.DocumentSequenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class SequenceGeneratorUtil {

    private final DocumentSequenceService documentSequenceService;

    /**
     * Generates a concurrency-safe, formatted document sequence string:
     * Format: {PREFIX}/{FINANCIAL_YEAR}/{BRANCH_CODE}/{00001}
     * Example: PO/26-27/M01/00001
     *
     * @param prefix Document code prefix (e.g. "PO", "GRN", "SI", "GATE")
     * @return Formatted document sequence number
     */
    public String nextNumber(String prefix) {
        return documentSequenceService.generateNextNumber(prefix);
    }

    /**
     * Generates sequence with custom branch code.
     */
    public String nextNumber(String prefix, String branchCode) {
        return documentSequenceService.generateNextNumber(prefix, branchCode);
    }

    /**
     * Generates sequence with custom branch code and custom transaction date.
     */
    public String nextNumber(String prefix, String branchCode, LocalDate transactionDate) {
        return documentSequenceService.generateNextNumber(prefix, branchCode, transactionDate);
    }
}
