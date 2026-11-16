package com.orbinexa.erp.repository;
import com.orbinexa.erp.entity.ReportRun;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ReportRunRepository extends JpaRepository<ReportRun, Long> { List<ReportRun> findTop30ByOrderByIdDesc(); }
