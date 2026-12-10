package com.orbinexa.erp.service.impl.support;

import com.orbinexa.erp.entity.PurchaseInvoice;
import com.orbinexa.erp.entity.PurchaseReturn;
import com.orbinexa.erp.service.AccountingService.JournalLineSpec;
import com.orbinexa.erp.service.JournalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * SRP Domain Handler encapsulating P2P double-entry journal postings and reversals.
 */
@Component
@RequiredArgsConstructor
public class ProcurementAccountingHandler {

    private static final int INVENTORY_ACCOUNT_CODE = 1300;
    private static final int ACCOUNTS_PAYABLE_CODE = 2000;
    private static final String PARTY_TYPE_SUPPLIER = "S";

    private final JournalService journalService;

    public void postPurchaseInvoiceJournal(PurchaseInvoice invoice) {
        journalService.postJournal("PI", invoice.getId(), List.of(
                new JournalLineSpec(INVENTORY_ACCOUNT_CODE, invoice.getTotalAmount(), BigDecimal.ZERO, null, null),
                new JournalLineSpec(ACCOUNTS_PAYABLE_CODE, BigDecimal.ZERO, invoice.getTotalAmount(), PARTY_TYPE_SUPPLIER, invoice.getSupplier().getId())
        ));
    }

    public void reversePurchaseInvoiceJournal(Long invoiceId) {
        journalService.reverseJournal("PI", invoiceId);
    }

    public void postPurchaseReturnJournal(PurchaseReturn purchaseReturn, Long supplierId, BigDecimal amount) {
        journalService.postJournal("PRT", purchaseReturn.getId(), List.of(
                new JournalLineSpec(ACCOUNTS_PAYABLE_CODE, amount, BigDecimal.ZERO, PARTY_TYPE_SUPPLIER, supplierId),
                new JournalLineSpec(INVENTORY_ACCOUNT_CODE, BigDecimal.ZERO, amount, null, null)
        ));
    }

    public void reversePurchaseReturnJournal(Long returnId) {
        journalService.reverseJournal("PRT", returnId);
    }
}

