package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.ReportDefinition;
import com.orbinexa.erp.entity.ReportRun;
import com.orbinexa.erp.entity.Role;
import com.orbinexa.erp.entity.User;
import com.orbinexa.erp.service.AdminReportService;
import com.orbinexa.erp.service.DashboardService;
import com.orbinexa.erp.service.ReportService;
import com.orbinexa.erp.service.UserAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Facade delegating to SRP/ISP-segregated UserAdminService, ReportService, and DashboardService
 * (maintaining backwards compatibility).
 */
@Service
@RequiredArgsConstructor
public class AdminReportServiceImpl implements AdminReportService {

    private final UserAdminService userAdminService;
    private final ReportService reportService;
    private final DashboardService dashboardService;

    @Override public List<User> getAllUsers() { return userAdminService.getAllUsers(); }
    @Override public User createUser(CreateUserRequest req) { return userAdminService.createUser(req); }
    @Override public void toggleUser(Long id) { userAdminService.toggleUser(id); }
    @Override public List<Role> getAllRoles() { return userAdminService.getAllRoles(); }
    @Override public Role createRole(String roleName) { return userAdminService.createRole(roleName); }
    @Override public void updateRolePermissions(RolePermissionRequest req) { userAdminService.updateRolePermissions(req); }

    @Override public List<ReportDefinition> getReports() { return reportService.getReports(); }
    @Override public ReportDefinition registerReport(RegisterReportRequest req) { return reportService.registerReport(req); }
    @Override public Map<String, Object> runReport(ReportRunRequest req) { return reportService.runReport(req); }
    @Override public List<ReportRun> getReportRuns() { return reportService.getReportRuns(); }

    @Override public Map<String, Object> getDashboardMetrics() { return dashboardService.getDashboardMetrics(); }
}
