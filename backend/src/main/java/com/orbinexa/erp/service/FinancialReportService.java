package com.orbinexa.erp.service;

import com.orbinexa.erp.entity.ChartOfAccount;

import java.util.List;
import java.util.Map;

/**
 * ISP-segregated service contract for Chart of Accounts and Financial Summary / Trial Balance.
 */
public interface FinancialReportService {
    List<ChartOfAccount> getChartOfAccounts();
    Map<String, Object> getFinancialSummary();
}

