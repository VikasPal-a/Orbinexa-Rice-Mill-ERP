package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.AuditLog;
import java.util.List;

public interface AuditService {
    void log(String action);
    List<AuditLog> getRecentLogs();
    PagedResponse<AuditLog> getAuditLogsPaged(int page, int size, String search);
}
