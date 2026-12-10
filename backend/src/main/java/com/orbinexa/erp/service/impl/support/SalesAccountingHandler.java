package com.orbinexa.erp.service.impl.support;

import com.orbinexa.erp.entity.SalesInvoice;
import com.orbinexa.erp.entity.SalesReturn;
import com.orbinexa.erp.service.AccountingService.JournalLineSpec;
import com.orbinexa.erp.service.JournalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * SRP Domain Handler encapsulating Order-to-Cash (O2C) double-entry journal postings and reversals.
 */
@Component
@RequiredArgsConstructor
public class SalesAccountingHandler {

    private static final int ACCOUNTS_RECEIVABLE_CODE = 1200;
    private static final int SALES_REVENUE_CODE = 4000;
    private static final int OUTPUT_GST_CODE = 2100;
    private static final String PARTY_TYPE_CUSTOMER = "C";

    private final JournalService journalService;

    public void postSalesInvoiceJournal(SalesInvoice invoice, GstCalculator.GstBreakdown tax) {
        List<JournalLineSpec> journalLines = new ArrayList<>();
        journalLines.add(new JournalLineSpec(
                ACCOUNTS_RECEIVABLE_CODE,
                tax.grandTotal(),
                BigDecimal.ZERO,
                PARTY_TYPE_CUSTOMER,
                invoice.getCustomer().getId()
        ));

        BigDecimal salesCredit = tax.taxableAmount().add(tax.freightCharges()).add(tax.roundOff());
        if (salesCredit.compareTo(BigDecimal.ZERO) > 0) {
            journalLines.add(new JournalLineSpec(
                    SALES_REVENUE_CODE,
                    BigDecimal.ZERO,
                    salesCredit,
                    null,
                    null
            ));
        }
        if (tax.totalGstAmount().compareTo(BigDecimal.ZERO) > 0) {
            journalLines.add(new JournalLineSpec(
                    OUTPUT_GST_CODE,
                    BigDecimal.ZERO,
                    tax.totalGstAmount(),
                    null,
                    null
            ));
        }

        journalService.postJournal("SI", invoice.getId(), journalLines);
    }

    public void reverseSalesInvoiceJournal(Long invoiceId) {
        journalService.reverseJournal("SI", invoiceId);
    }

    public void postSalesReturnJournal(SalesReturn salesReturn, Long customerId, BigDecimal amount) {
        journalService.postJournal("SRT", salesReturn.getId(), List.of(
                new JournalLineSpec(SALES_REVENUE_CODE, amount, BigDecimal.ZERO, null, null),
                new JournalLineSpec(ACCOUNTS_RECEIVABLE_CODE, BigDecimal.ZERO, amount, PARTY_TYPE_CUSTOMER, customerId)
        ));
    }

    public void reverseSalesReturnJournal(Long returnId) {
        journalService.reverseJournal("SRT", returnId);
    }
}
