package com.orbinexa.erp.repository;
import com.orbinexa.erp.entity.PurchaseReturn;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PurchaseReturnRepository extends JpaRepository<PurchaseReturn, Long> { List<PurchaseReturn> findByPurchaseInvoiceId(Long invoiceId); }
