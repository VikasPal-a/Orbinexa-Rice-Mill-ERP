package com.orbinexa.erp.repository;
import com.orbinexa.erp.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> { List<AuditLog> findTop80ByOrderByIdDesc(); }
