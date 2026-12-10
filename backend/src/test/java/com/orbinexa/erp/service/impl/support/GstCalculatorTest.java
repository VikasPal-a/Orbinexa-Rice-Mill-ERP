package com.orbinexa.erp.service.impl.support;

import com.orbinexa.erp.entity.DeliveryChallanLine;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GstCalculatorTest {

    @Test
    void splitsIntraStateGstIntoCgstAndSgstWithDiscountAndFreight() {
        GstCalculator calc = new GstCalculator();
        ReflectionTestUtils.setField(calc, "millState", "Uttar Pradesh");

        DeliveryChallanLine line = DeliveryChallanLine.builder()
                .quantity(new BigDecimal("1000"))
                .rate(new BigDecimal("60.00"))
                .discountPercent(new BigDecimal("5"))
                .gstRate(new BigDecimal("5"))
                .build();

        GstCalculator.GstBreakdown res = calc.computeInvoiceTotals(
                List.of(line), "Uttar Pradesh", new BigDecimal("1000.00")
        );

        // Gross = 60,000; 5% discount = 3,000 -> Taxable = 57,000
        // GST 5% of 57,000 = 2,850 -> CGST 1,425 + SGST 1,425, IGST = 0
        // Freight = 1,000 -> Grand Total = 60,850.00
        assertEquals("INTRA_STATE", res.supplyType());
        assertEquals(new BigDecimal("3000.00"), res.discountAmount());
        assertEquals(new BigDecimal("57000.00"), res.taxableAmount());
        assertEquals(new BigDecimal("1425.00"), res.cgstAmount());
        assertEquals(new BigDecimal("1425.00"), res.sgstAmount());
        assertEquals(new BigDecimal("0.00"), res.igstAmount());
        assertEquals(new BigDecimal("2850.00"), res.totalGstAmount());
        assertEquals(new BigDecimal("60850.00"), res.grandTotal());
    }

    @Test
    void calculatesInterStateIgstWhenPlaceOfSupplyDiffers() {
        GstCalculator calc = new GstCalculator();
        ReflectionTestUtils.setField(calc, "millState", "Uttar Pradesh");

        DeliveryChallanLine line = DeliveryChallanLine.builder()
                .quantity(new BigDecimal("500"))
                .rate(new BigDecimal("40.00"))
                .discountPercent(BigDecimal.ZERO)
                .gstRate(new BigDecimal("5"))
                .build();

        GstCalculator.GstBreakdown res = calc.computeInvoiceTotals(
                List.of(line), "Maharashtra", BigDecimal.ZERO
        );

        assertEquals("INTER_STATE", res.supplyType());
        assertEquals(new BigDecimal("20000.00"), res.taxableAmount());
        assertEquals(new BigDecimal("0.00"), res.cgstAmount());
        assertEquals(new BigDecimal("0.00"), res.sgstAmount());
        assertEquals(new BigDecimal("1000.00"), res.igstAmount());
        assertEquals(new BigDecimal("21000.00"), res.grandTotal());
    }
}

