package com.orbinexa.erp.controller;
import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class AdminReportController {
    private final DashboardService dashboardService;
    private final ReportService reportService;
    private final UserAdminService userAdminService;
    private final AuditService auditService;
    @GetMapping("/dashboard") public Map<String, Object> getDashboard() { return dashboardService.getDashboardMetrics(); }
    @GetMapping("/reports") @PreAuthorize("hasAuthority('PERM_RPT')") public List<ReportDefinition> getReports() { return reportService.getReports(); }
    @PostMapping("/reports/run") @PreAuthorize("hasAuthority('PERM_RPT')") public Map<String, Object> runReport(@Valid @RequestBody ReportRunRequest req) { return reportService.runReport(req); }
    @GetMapping("/admin/users") @PreAuthorize("hasAuthority('PERM_ADM')") public List<User> getUsers() { return userAdminService.getAllUsers(); }
    @PostMapping("/admin/users") @PreAuthorize("hasAuthority('PERM_ADM')") public User createUser(@Valid @RequestBody CreateUserRequest req) { return userAdminService.createUser(req); }
    @PatchMapping("/admin/users/{id}/toggle") @PreAuthorize("hasAuthority('PERM_ADM')") public ResponseEntity<Void> toggleUser(@PathVariable Long id) { userAdminService.toggleUser(id); return ResponseEntity.ok().build(); }
    @GetMapping("/admin/roles") @PreAuthorize("hasAuthority('PERM_ADM')") public List<Role> getRoles() { return userAdminService.getAllRoles(); }
    @GetMapping("/admin/audit") @PreAuthorize("hasAuthority('PERM_ADM')") public List<AuditLog> getAuditLogs() { return auditService.getRecentLogs(); }
    @GetMapping("/admin/audit/paged") @PreAuthorize("hasAuthority('PERM_ADM')") public PagedResponse<AuditLog> getAuditLogsPaged(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "15") int size, @RequestParam(required = false) String search) { return auditService.getAuditLogsPaged(page, size, search); }
}
