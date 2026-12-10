package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.AuditLog;
import com.orbinexa.erp.repository.AuditLogRepository;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.util.PaginationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {
    private final AuditLogRepository auditLogRepository;

    @Override
    public void log(String action) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String user = (auth != null && auth.isAuthenticated()) ? auth.getName() : "system";
        auditLogRepository.save(AuditLog.builder().eventTime(LocalDateTime.now()).username(user).actionDesc(action).build());
    }

    @Override
    public List<AuditLog> getRecentLogs() {
        return auditLogRepository.findTop80ByOrderByIdDesc();
    }

    @Override
    public PagedResponse<AuditLog> getAuditLogsPaged(int page, int size, String search) {
        return PagedResponse.of(auditLogRepository.findPaged(PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size)));
    }
}
