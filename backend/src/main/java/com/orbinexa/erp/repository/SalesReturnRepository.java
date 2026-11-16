package com.orbinexa.erp.repository;
import com.orbinexa.erp.entity.SalesReturn;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SalesReturnRepository extends JpaRepository<SalesReturn, Long> { List<SalesReturn> findBySalesInvoiceId(Long invoiceId); }
