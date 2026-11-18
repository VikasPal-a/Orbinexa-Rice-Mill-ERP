package com.orbinexa.erp.util;

import java.time.LocalDate;
import java.time.Month;

/**
 * Utility to calculate Indian Financial Year (April 1 to March 31).
 * Example:
 * - Nov 2026 -> "26-27"
 * - Feb 2027 -> "26-27"
 * - Apr 2027 -> "27-28"
 */
public final class IndianFinancialYearUtil {

    private IndianFinancialYearUtil() {}

    /**
     * Calculates the FY string (e.g., "26-27") for the current system date.
     */
    public static String getCurrentFinancialYear() {
        return getFinancialYear(LocalDate.now());
    }

    /**
     * Calculates the FY string for any transaction date (supports backdated/future vouchers).
     *
     * @param date Transaction date
     * @return Formatted FY string (e.g. "26-27")
     */
    public static String getFinancialYear(LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }

        int year = date.getYear();
        int month = date.getMonthValue();

        int startYear;
        int endYear;

        // If April (month 4) or later, FY is [year to year+1]
        if (month >= Month.APRIL.getValue()) {
            startYear = year;
            endYear = year + 1;
        } else {
            // If Jan, Feb, Mar, FY is [year-1 to year]
            startYear = year - 1;
            endYear = year;
        }

        int startYearShort = startYear % 100;
        int endYearShort = endYear % 100;

        return String.format("%02d-%02d", startYearShort, endYearShort);
    }
}

