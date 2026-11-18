package com.orbinexa.erp.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IndianFinancialYearUtilTest {

    @Test
    @DisplayName("April 2026 should be FY 26-27")
    void testAprilStartOfYear() {
        LocalDate date = LocalDate.of(2026, 4, 1);
        assertEquals("26-27", IndianFinancialYearUtil.getFinancialYear(date));
    }

    @Test
    @DisplayName("November 2026 should be FY 26-27")
    void testMidYear() {
        LocalDate date = LocalDate.of(2026, 11, 15);
        assertEquals("26-27", IndianFinancialYearUtil.getFinancialYear(date));
    }

    @Test
    @DisplayName("March 31, 2027 should still be FY 26-27")
    void testEndOfFinancialYear() {
        LocalDate date = LocalDate.of(2027, 3, 31);
        assertEquals("26-27", IndianFinancialYearUtil.getFinancialYear(date));
    }

    @Test
    @DisplayName("April 1, 2027 should rollover to FY 27-28")
    void testNewFinancialYearRollover() {
        LocalDate date = LocalDate.of(2027, 4, 1);
        assertEquals("27-28", IndianFinancialYearUtil.getFinancialYear(date));
    }

    @Test
    @DisplayName("January 2028 should belong to FY 27-28")
    void testNewCalendarYearBeforeMarch() {
        LocalDate date = LocalDate.of(2028, 1, 10);
        assertEquals("27-28", IndianFinancialYearUtil.getFinancialYear(date));
    }
}

