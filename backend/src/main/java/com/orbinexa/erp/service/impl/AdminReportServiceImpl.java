package com.orbinexa.erp.service.impl;
import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.exceptions.*;
import com.orbinexa.erp.repository.*;
import com.orbinexa.erp.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.LocalDateTime;
import java.util.*;

@Service @RequiredArgsConstructor
public class AdminReportServiceImpl implements AdminReportService {
    private final UserRepository userRepo; private final RoleRepository roleRepo; private final PasswordEncoder passwordEncoder;
    private final ReportDefinitionRepository reportDefRepo; private final ReportRunRepository reportRunRepo;
    private final PurchaseOrderRepository poRepo; private final SalesOrderRepository soRepo;
    private final GoodsReceiptRepository grnRepo; private final PurchaseInvoiceRepository piRepo;
    private final SalesInvoiceRepository siRepo; private final ProductionOrderRepository prodRepo;
    private final InventoryProductionService invService; private final AccountingService accService; private final AuditService auditService;

    @Override public List<User> getAllUsers() { return userRepo.findAll(); }
    @Override @Transactional public User createUser(CreateUserRequest req) {
        if (userRepo.existsByUsername(req.getUsername().trim())) throw new BusinessRuleException("Username exists");
        Role role = roleRepo.findByName(req.getRoleName()).orElseThrow();
        return userRepo.save(User.builder().username(req.getUsername().trim()).password(passwordEncoder.encode(req.getPassword())).role(role).active(true).build());
    }
    @Override @Transactional public void toggleUser(Long id) {
        User u = userRepo.findById(id).orElseThrow();
        if ("admin".equalsIgnoreCase(u.getUsername())) throw new BusinessRuleException("Cannot disable admin");
        u.setActive(!Boolean.TRUE.equals(u.getActive())); userRepo.save(u);
    }
    @Override public List<Role> getAllRoles() { return roleRepo.findAll(); }
    @Override @Transactional public Role createRole(String roleName) { return roleRepo.save(Role.builder().name(roleName.trim()).permissions("").build()); }
    @Override @Transactional public void updateRolePermissions(RolePermissionRequest req) {
        Role role = roleRepo.findByName(req.getRoleName()).orElseThrow();
        role.setPermissions(String.join(" ", req.getPermissions())); roleRepo.save(role);
    }
    @Override public List<ReportDefinition> getReports() { return reportDefRepo.findAll(); }
    @Override @Transactional public ReportDefinition registerReport(RegisterReportRequest req) {
        return reportDefRepo.save(new ReportDefinition(req.getCode().trim().toUpperCase(), req.getName().trim(), req.getDatasetKey()));
    }
    @Override public Map<String, Object> runReport(ReportRunRequest req) {
        String user = SecurityContextHolder.getContext().getAuthentication().getName();
        ReportDefinition def = reportDefRepo.findById(req.getReportCode()).orElseThrow();
        List<String> headers = List.of("Material", "Balance (Kg)");
        List<List<Object>> rows = new ArrayList<>();
        invService.getCurrentStockSummary().forEach(m -> rows.add(List.of(m.get("name"), m.get("balance"))));
        reportRunRepo.save(ReportRun.builder().runTime(LocalDateTime.now()).username(user).reportCode(def.getCode()).status("OK").build());
        return Map.of("title", def.getName(), "headers", headers, "rows", rows);
    }
    @Override public List<ReportRun> getReportRuns() { return reportRunRepo.findTop30ByOrderByIdDesc(); }
    @Override public Map<String, Object> getDashboardMetrics() {
        BigDecimal purchases = piRepo.findAll().stream().filter(i -> i.getStatus() == PurchaseInvoice.Status.POSTED).map(PurchaseInvoice::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal sales = siRepo.findAll().stream().filter(i -> i.getStatus() == SalesInvoice.Status.POSTED).map(SalesInvoice::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        long pendingDrafts = poRepo.findAll().stream().filter(o -> o.getStatus() == PurchaseOrder.Status.DRAFT).count() + soRepo.findAll().stream().filter(o -> o.getStatus() == SalesOrder.Status.DRAFT).count();
        long pendingQc = grnRepo.findAll().stream().filter(g -> g.getStatus() == GoodsReceipt.Status.QC_PENDING).count();
        Map<String, Object> fin = accService.getFinancialSummary();
        return Map.of("totalPurchases", purchases, "totalSales", sales, "payable", fin.get("liabilities"), "receivable", fin.get("assets"), "pendingOrders", pendingDrafts, "pendingQc", pendingQc, "stock", invService.getCurrentStockSummary());
    }
}
