package com.orbinexa.erp.service;
import com.orbinexa.erp.entity.AuditLog;
import java.util.List;
public interface AuditService { void log(String action); List<AuditLog> getRecentLogs(); }
