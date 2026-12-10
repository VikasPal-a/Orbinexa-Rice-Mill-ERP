package com.orbinexa.erp.service.impl.support;

import com.orbinexa.erp.entity.Party;
import com.orbinexa.erp.entity.SalesInvoice;
import com.orbinexa.erp.entity.SalesReturn;
import com.orbinexa.erp.service.AccountingService.JournalLineSpec;
import com.orbinexa.erp.service.JournalService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SalesAccountingHandlerTest {

    @Mock
    private JournalService journalService;

    @InjectMocks
    private SalesAccountingHandler handler;

    @Captor
    private ArgumentCaptor<List<JournalLineSpec>> linesCaptor;

    @Test
    void postSalesInvoiceJournalPostsBalancedArRevenueAndGstLines() {
        Party customer = Party.builder().id(11L).name("Sunrise Traders").build();
        SalesInvoice invoice = SalesInvoice.builder().id(101L).customer(customer).build();
        GstCalculator.GstBreakdown tax = new GstCalculator.GstBreakdown(
                "INTRA_STATE",
                BigDecimal.ZERO,
                new BigDecimal("10000.00"),
                new BigDecimal("250.00"),
                new BigDecimal("250.00"),
                BigDecimal.ZERO,
                new BigDecimal("500.00"),
                new BigDecimal("200.00"),
                BigDecimal.ZERO,
                new BigDecimal("10700.00")
        );

        handler.postSalesInvoiceJournal(invoice, tax);

        verify(journalService).postJournal(eq("SI"), eq(101L), linesCaptor.capture());
        List<JournalLineSpec> lines = linesCaptor.getValue();
        assertEquals(3, lines.size());
        assertEquals(1200, lines.get(0).accountCode());
        assertEquals(new BigDecimal("10700.00"), lines.get(0).debit());
        assertEquals("C", lines.get(0).partyType());
        assertEquals(11L, lines.get(0).partyId());

        assertEquals(4000, lines.get(1).accountCode());
        assertEquals(new BigDecimal("10200.00"), lines.get(1).credit());

        assertEquals(2100, lines.get(2).accountCode());
        assertEquals(new BigDecimal("500.00"), lines.get(2).credit());
    }

    @Test
    void postAndReverseSalesReturnDelegatesToJournalService() {
        SalesReturn srt = SalesReturn.builder().id(77L).returnNo("SRT-001").build();

        handler.postSalesReturnJournal(srt, 11L, new BigDecimal("2500.00"));
        verify(journalService).postJournal(eq("SRT"), eq(77L), linesCaptor.capture());
        List<JournalLineSpec> lines = linesCaptor.getValue();
        assertEquals(4000, lines.get(0).accountCode());
        assertEquals(new BigDecimal("2500.00"), lines.get(0).debit());
        assertEquals(1200, lines.get(1).accountCode());
        assertEquals(new BigDecimal("2500.00"), lines.get(1).credit());
        assertEquals("C", lines.get(1).partyType());

        handler.reverseSalesReturnJournal(77L);
        verify(journalService).reverseJournal("SRT", 77L);
    }
}

