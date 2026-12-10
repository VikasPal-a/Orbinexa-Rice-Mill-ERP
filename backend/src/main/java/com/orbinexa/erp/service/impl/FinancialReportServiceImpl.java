package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.entity.ChartOfAccount;
import com.orbinexa.erp.repository.ChartOfAccountRepository;
import com.orbinexa.erp.repository.JournalEntryRepository;
import com.orbinexa.erp.service.FinancialReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FinancialReportServiceImpl implements FinancialReportService {

    private final ChartOfAccountRepository coaRepo;
    private final JournalEntryRepository journalRepo;

    @Override
    @Transactional(readOnly = true)
    public List<ChartOfAccount> getChartOfAccounts() {
        return coaRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getFinancialSummary() {
        List<ChartOfAccount> accounts = coaRepo.findAll();
        Map<Integer, BigDecimal[]> totalsByAccount = new HashMap<>();
        for (Object[] row : journalRepo.getAccountTrialBalanceAggregates()) {
            totalsByAccount.put((Integer) row[0], new BigDecimal[]{(BigDecimal) row[1], (BigDecimal) row[2]});
        }

        List<Map<String, Object>> trialBalance = new ArrayList<>();
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        BigDecimal assets = BigDecimal.ZERO;
        BigDecimal liabilities = BigDecimal.ZERO;
        BigDecimal equity = BigDecimal.ZERO;

        for (ChartOfAccount acc : accounts) {
            BigDecimal[] pair = totalsByAccount.getOrDefault(acc.getCode(), new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            BigDecimal dr = pair[0];
            BigDecimal cr = pair[1];
            trialBalance.add(Map.of("code", acc.getCode(), "name", acc.getName(), "type", acc.getAccountType(), "debit", dr, "credit", cr));

            switch (acc.getAccountType()) {
                case INCOME -> income = income.add(cr.subtract(dr));
                case EXPENSE -> expense = expense.add(dr.subtract(cr));
                case ASSET -> assets = assets.add(dr.subtract(cr));
                case LIABILITY -> liabilities = liabilities.add(cr.subtract(dr));
                case EQUITY -> equity = equity.add(cr.subtract(dr));
            }
        }

        Map<String, Object> res = new HashMap<>();
        res.put("trialBalance", trialBalance);
        res.put("income", income);
        res.put("expense", expense);
        res.put("profit", income.subtract(expense));
        res.put("assets", assets);
        res.put("liabilities", liabilities);
        res.put("equity", equity);
        return res;
    }
}

