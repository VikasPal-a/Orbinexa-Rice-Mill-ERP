package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.RegisterReportRequest;
import com.orbinexa.erp.dto.ErpDtos.ReportRunRequest;
import com.orbinexa.erp.entity.ReportDefinition;
import com.orbinexa.erp.entity.ReportRun;

import java.util.List;
import java.util.Map;

/**
 * ISP-segregated service contract for Report Registration and Execution.
 */
public interface ReportService {
    List<ReportDefinition> getReports();
    ReportDefinition registerReport(RegisterReportRequest req);
    Map<String, Object> runReport(ReportRunRequest req);
    List<ReportRun> getReportRuns();
}

