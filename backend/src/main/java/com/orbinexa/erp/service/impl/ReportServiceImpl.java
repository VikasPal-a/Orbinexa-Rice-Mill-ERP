package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.RegisterReportRequest;
import com.orbinexa.erp.dto.ErpDtos.ReportRunRequest;
import com.orbinexa.erp.entity.ReportDefinition;
import com.orbinexa.erp.entity.ReportRun;
import com.orbinexa.erp.repository.ReportDefinitionRepository;
import com.orbinexa.erp.repository.ReportRunRepository;
import com.orbinexa.erp.service.ReportService;
import com.orbinexa.erp.service.StockLedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ReportDefinitionRepository reportDefRepo;
    private final ReportRunRepository reportRunRepo;
    private final StockLedgerService stockLedgerService;

    @Override
    @Transactional(readOnly = true)
    public List<ReportDefinition> getReports() {
        return reportDefRepo.findAll();
    }

    @Override
    @Transactional
    public ReportDefinition registerReport(RegisterReportRequest req) {
        return reportDefRepo.save(new ReportDefinition(req.getCode().trim().toUpperCase(), req.getName().trim(), req.getDatasetKey()));
    }

    @Override
    @Transactional
    public Map<String, Object> runReport(ReportRunRequest req) {
        String user = SecurityContextHolder.getContext().getAuthentication().getName();
        ReportDefinition def = reportDefRepo.findById(req.getReportCode()).orElseThrow();
        List<String> headers = List.of("Material", "Balance (Kg)");
        List<List<Object>> rows = new ArrayList<>();
        stockLedgerService.getCurrentStockSummary().forEach(m -> rows.add(List.of(m.get("name"), m.get("balance"))));
        reportRunRepo.save(ReportRun.builder()
                .runTime(LocalDateTime.now())
                .username(user)
                .reportCode(def.getCode())
                .status("OK")
                .build());
        return Map.of("title", def.getName(), "headers", headers, "rows", rows);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportRun> getReportRuns() {
        return reportRunRepo.findTop30ByOrderByIdDesc();
    }
}

