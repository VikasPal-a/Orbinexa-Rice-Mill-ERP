package com.orbinexa.erp.service;

import java.time.LocalDate;

public interface DocumentSequenceService {

    /**
     * Generates the next sequential formatted document number.
     * Format: {DOC_TYPE}/{FINANCIAL_YEAR}/{BRANCH_CODE}/{00001}
     * Example: PO/26-27/M01/00001, GRN/26-27/M01/00045
     *
     * @param docType Document type prefix (e.g., "PO", "GRN", "GATE", "INV", "DC")
     * @param branchCode Mill unit/branch identifier (e.g., "M01", "M02")
     * @param transactionDate Transaction date used to determine the Indian Financial Year
     * @return Fully formatted, concurrency-safe document code
     */
    String generateNextNumber(String docType, String branchCode, LocalDate transactionDate);

    /**
     * Generates the next sequential formatted document number using current date and specified branch.
     */
    String generateNextNumber(String docType, String branchCode);

    /**
     * Generates the next sequential formatted document number using current date and default branch ("M01").
     */
    String generateNextNumber(String docType);
}

