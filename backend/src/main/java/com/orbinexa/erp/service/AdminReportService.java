package com.orbinexa.erp.service;
import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import java.util.*;
public interface AdminReportService {
    List<User> getAllUsers(); User createUser(CreateUserRequest req); void toggleUser(Long id);
    List<Role> getAllRoles(); Role createRole(String roleName); void updateRolePermissions(RolePermissionRequest req);
    List<ReportDefinition> getReports(); ReportDefinition registerReport(RegisterReportRequest req);
    Map<String, Object> runReport(ReportRunRequest req); List<ReportRun> getReportRuns();
    Map<String, Object> getDashboardMetrics();
}
