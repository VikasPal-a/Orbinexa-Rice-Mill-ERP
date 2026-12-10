package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.DeliveryDispatchRequest;
import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.entity.DeliveryChallan;
import com.orbinexa.erp.entity.DeliveryChallanLine;
import com.orbinexa.erp.entity.SalesOrder;
import com.orbinexa.erp.entity.SalesOrderLine;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.exceptions.ResourceNotFoundException;
import com.orbinexa.erp.repository.DeliveryChallanRepository;
import com.orbinexa.erp.repository.SalesOrderRepository;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.service.DeliveryChallanService;
import com.orbinexa.erp.service.StockLedgerService;
import com.orbinexa.erp.service.impl.support.WeighbridgeCalculator;
import com.orbinexa.erp.util.PaginationUtil;
import com.orbinexa.erp.util.SequenceGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeliveryChallanServiceImpl implements DeliveryChallanService {

    private final DeliveryChallanRepository dcRepo;
    private final SalesOrderRepository soRepo;
    private final StockLedgerService stockLedgerService;
    private final WeighbridgeCalculator weighbridgeCalculator;
    private final SequenceGeneratorUtil seqUtil;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public List<DeliveryChallan> getDeliveryChallans(DeliveryChallan.Status status, Long customerId, String vehicleNumber) {
        return dcRepo.findFiltered(status, customerId, PaginationUtil.normalizeSearch(vehicleNumber));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<DeliveryChallan> getDeliveryChallansPaged(int page, int size, String search, DeliveryChallan.Status status, Long customerId) {
        Page<Long> idPage = dcRepo.findPagedIds(status, customerId, PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size));
        if (idPage.isEmpty()) {
            return PagedResponse.of(idPage, Collections.emptyList());
        }
        return PagedResponse.of(idPage, dcRepo.findByIdInWithDetails(idPage.getContent()));
    }

    @Override
    @Transactional
    public DeliveryChallan deliverSalesOrder(Long soId, DeliveryDispatchRequest req) {
        SalesOrder so = soRepo.findById(soId)
                .orElseThrow(() -> new ResourceNotFoundException("Sales order not found"));
        if (so.getStatus() != SalesOrder.Status.APPROVED) {
            throw new BusinessRuleException("Delivery needs APPROVED order");
        }

        BigDecimal gross = req != null ? req.getGrossWeight() : null;
        BigDecimal tare = req != null ? req.getTareWeight() : null;
        BigDecimal net = weighbridgeCalculator.resolveNetWeight(gross, tare, req != null ? req.getNetWeight() : null);

        String warehouse = (req != null && req.getWarehouseName() != null && !req.getWarehouseName().isBlank())
                ? req.getWarehouseName() : "Main Warehouse";
        String vehicle = req != null ? req.getVehicleNumber() : null;
        String ewayBill = req != null ? req.getEwayBillNo() : null;

        DeliveryChallan dc = DeliveryChallan.builder()
                .dcNo(seqUtil.nextNumber("DC"))
                .salesOrder(so)
                .deliveryDate(LocalDate.now())
                .vehicleNumber(vehicle)
                .driverName(req != null ? req.getDriverName() : null)
                .driverPhone(req != null ? req.getDriverPhone() : null)
                .transporterName(req != null ? req.getTransporterName() : null)
                .lrNumber(req != null ? req.getLrNumber() : null)
                .ewayBillNo(ewayBill)
                .grossWeight(gross)
                .tareWeight(tare)
                .netWeight(net)
                .bagCount(req != null ? req.getBagCount() : null)
                .warehouseName(warehouse)
                .remarks(req != null ? req.getRemarks() : null)
                .status(DeliveryChallan.Status.DELIVERED)
                .build();

        String customerName = so.getCustomer() != null ? so.getCustomer().getName() : null;
        String dispatchRemarks = "O2C Dispatch for " + so.getSoNo() + (ewayBill != null ? " | EWB: " + ewayBill : "");

        for (SalesOrderLine l : so.getLines()) {
            BigDecimal available = stockLedgerService.getAvailableBalance(l.getMaterial().getId());
            if (available.compareTo(l.getQuantity()) < 0) {
                throw new BusinessRuleException("Insufficient stock for " + l.getMaterial().getName()
                        + " (Available: " + available + ", Required: " + l.getQuantity() + ")");
            }
            stockLedgerService.recordMovement(
                    l.getMaterial(),
                    l.getQuantity().negate(),
                    dc.getDcNo(),
                    "SALES_OUT",
                    customerName,
                    warehouse,
                    vehicle,
                    dispatchRemarks
            );
            dc.getLines().add(DeliveryChallanLine.builder()
                    .deliveryChallan(dc)
                    .material(l.getMaterial())
                    .quantity(l.getQuantity())
                    .rate(l.getRate())
                    .bagCount(l.getBagCount())
                    .packagingType(l.getPackagingType())
                    .discountPercent(l.getDiscountPercent())
                    .gstRate(l.getGstRate())
                    .build());
        }

        DeliveryChallan saved = dcRepo.save(dc);
        so.setStatus(SalesOrder.Status.DELIVERED);
        soRepo.save(so);

        auditService.log("Delivered " + saved.getDcNo() + " (Vehicle: " + vehicle + ")");
        return saved;
    }

    @Override
    @Transactional
    public DeliveryChallan deliverSalesOrder(Long soId) {
        return deliverSalesOrder(soId, null);
    }
}

