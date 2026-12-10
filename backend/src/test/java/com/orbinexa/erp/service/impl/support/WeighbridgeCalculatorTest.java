package com.orbinexa.erp.service.impl.support;

import com.orbinexa.erp.entity.Voucher;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class WeighbridgeCalculatorTest {

    private final WeighbridgeCalculator calculator = new WeighbridgeCalculator();

    @Test
    void calculatesNetWeightFromGrossAndTare() {
        BigDecimal net = calculator.resolveNetWeight(
                new BigDecimal("32000.000"),
                new BigDecimal("10000.000"),
                null
        );
        assertEquals(new BigDecimal("22000.000"), net);
    }

    @Test
    void throwsWhenGrossWeightIsLessThanTare() {
        assertThrows(BusinessRuleException.class, () ->
                calculator.resolveNetWeight(new BigDecimal("9000"), new BigDecimal("10000"), null)
        );
    }

    @Test
    void usesExplicitNetWeightWhenValid() {
        BigDecimal net = calculator.resolveNetWeight(null, null, new BigDecimal("1500"));
        assertEquals(new BigDecimal("1500"), net);
    }

    @Test
    void paymentModesMapToExpectedGlAccounts() {
        assertEquals(1000, Voucher.PaymentMode.CASH.getGlAccountCode());
        assertEquals(1100, Voucher.PaymentMode.BANK.getGlAccountCode());
        assertEquals(1100, Voucher.PaymentMode.CHEQUE.getGlAccountCode());
        assertEquals(1100, Voucher.PaymentMode.UPI.getGlAccountCode());
    }
}

