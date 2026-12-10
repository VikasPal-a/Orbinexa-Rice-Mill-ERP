package com.orbinexa.erp.service;

import java.util.Map;

/**
 * ISP-segregated service contract for Executive ERP Dashboard KPIs.
 */
public interface DashboardService {
    Map<String, Object> getDashboardMetrics();
}

