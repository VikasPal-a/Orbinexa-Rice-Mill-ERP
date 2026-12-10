package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.entity.GoodsReceipt;
import com.orbinexa.erp.entity.PurchaseInvoice;
import com.orbinexa.erp.entity.PurchaseOrder;
import com.orbinexa.erp.entity.SalesInvoice;
import com.orbinexa.erp.entity.SalesOrder;
import com.orbinexa.erp.repository.GoodsReceiptRepository;
import com.orbinexa.erp.repository.PurchaseInvoiceRepository;
import com.orbinexa.erp.repository.PurchaseOrderRepository;
import com.orbinexa.erp.repository.SalesInvoiceRepository;
import com.orbinexa.erp.repository.SalesOrderRepository;
import com.orbinexa.erp.service.DashboardService;
import com.orbinexa.erp.service.FinancialReportService;
import com.orbinexa.erp.service.StockLedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final PurchaseOrderRepository poRepo;
    private final SalesOrderRepository soRepo;
    private final GoodsReceiptRepository grnRepo;
    private final PurchaseInvoiceRepository piRepo;
    private final SalesInvoiceRepository siRepo;
    private final StockLedgerService stockLedgerService;
    private final FinancialReportService financialReportService;

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardMetrics() {
        List<PurchaseInvoice.Status> postedInvoiceStatuses = List.of(PurchaseInvoice.Status.POSTED, PurchaseInvoice.Status.APPROVED);
        BigDecimal purchases = piRepo.sumTotalAmountByStatusIn(postedInvoiceStatuses);
        BigDecimal pendingPayments = piRepo.sumPendingAmountByStatusIn(postedInvoiceStatuses);
        BigDecimal sales = siRepo.sumTotalAmountByStatus(SalesInvoice.Status.POSTED);
        BigDecimal pendingCollections = siRepo.sumPendingAmountByStatus(SalesInvoice.Status.POSTED);
        long pendingDrafts = poRepo.countByStatus(PurchaseOrder.Status.DRAFT) + soRepo.countByStatus(SalesOrder.Status.DRAFT);
        long pendingQc = grnRepo.countByStatus(GoodsReceipt.Status.QC_PENDING);
        long pendingInvoices = piRepo.countByStatus(PurchaseInvoice.Status.PENDING_APPROVAL);
        Map<String, Object> fin = financialReportService.getFinancialSummary();

        return Map.of(
                "totalPurchases", purchases,
                "pendingPayments", pendingPayments,
                "totalSales", sales,
                "pendingCollections", pendingCollections,
                "payable", fin.get("liabilities"),
                "receivable", fin.get("assets"),
                "pendingOrders", pendingDrafts,
                "pendingQc", pendingQc,
                "pendingInvoices", pendingInvoices,
                "stock", stockLedgerService.getCurrentStockSummary()
        );
    }
}

