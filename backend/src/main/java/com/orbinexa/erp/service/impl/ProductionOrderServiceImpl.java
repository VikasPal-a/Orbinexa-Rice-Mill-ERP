package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.ProductionRequest;
import com.orbinexa.erp.entity.Material;
import com.orbinexa.erp.entity.ProductionOrder;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.exceptions.ResourceNotFoundException;
import com.orbinexa.erp.repository.MaterialRepository;
import com.orbinexa.erp.repository.ProductionOrderRepository;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.service.ProductionOrderService;
import com.orbinexa.erp.service.StockLedgerService;
import com.orbinexa.erp.util.PaginationUtil;
import com.orbinexa.erp.util.SequenceGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductionOrderServiceImpl implements ProductionOrderService {

    private final MaterialRepository materialRepo;
    private final ProductionOrderRepository prodRepo;
    private final StockLedgerService stockLedgerService;
    private final SequenceGeneratorUtil seqUtil;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public List<ProductionOrder> getAllProductionOrders() {
        return prodRepo.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ProductionOrder> getProductionOrdersPaged(int page, int size, String search, ProductionOrder.Status status) {
        return PagedResponse.of(prodRepo.findPaged(status, PaginationUtil.normalizeSearch(search), PaginationUtil.of(page, size)));
    }

    @Override
    @Transactional
    public ProductionOrder createProductionOrder(ProductionRequest req) {
        Material paddy = requireMaterial("Paddy");
        Material rice = requireMaterial("Rice");
        Material bran = requireMaterial("Bran");
        Material husk = requireMaterial("Husk");

        if (req.getRiceQty().add(req.getBranQty()).add(req.getHuskQty()).compareTo(req.getPaddyQty()) > 0) {
            throw new BusinessRuleException("Output cannot exceed paddy");
        }
        stockLedgerService.ensureAvailableStock(paddy.getId(), req.getPaddyQty(), "Not enough paddy");

        String prodNo = seqUtil.nextNumber("PRD");
        stockLedgerService.recordMovement(paddy, req.getPaddyQty().negate(), prodNo, "MILLS_PROD_OUT", null, "Milling Plant", null, "Paddy Milling Input");
        recordOutputIfPositive(rice, req.getRiceQty(), prodNo, "Main Warehouse", "Milled Rice Output");
        recordOutputIfPositive(bran, req.getBranQty(), prodNo, "Main Warehouse", "Rice Bran By-Product");
        recordOutputIfPositive(husk, req.getHuskQty(), prodNo, "Husk Yard", "Rice Husk By-Product");

        ProductionOrder prd = prodRepo.save(ProductionOrder.builder()
                .prodNo(prodNo)
                .prodDate(LocalDate.now())
                .paddyQty(req.getPaddyQty())
                .riceQty(req.getRiceQty())
                .branQty(req.getBranQty())
                .huskQty(req.getHuskQty())
                .status(ProductionOrder.Status.DONE)
                .build());
        auditService.log("Production " + prodNo);
        return prd;
    }

    @Override
    @Transactional
    public void cancelProductionOrder(Long id) {
        ProductionOrder prd = prodRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Production order not found"));
        if (prd.getStatus() != ProductionOrder.Status.DONE) {
            throw new BusinessRuleException("Already cancelled");
        }
        stockLedgerService.reverseMovements(prd.getProdNo());
        prd.setStatus(ProductionOrder.Status.CANCELLED);
        prodRepo.save(prd);
        auditService.log("Cancelled production " + prd.getProdNo());
    }

    private Material requireMaterial(String name) {
        return materialRepo.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Material " + name + " not found"));
    }

    private void recordOutputIfPositive(Material mat, BigDecimal qty, String prodNo, String warehouse, String remarks) {
        if (qty.compareTo(BigDecimal.ZERO) > 0) {
            stockLedgerService.recordMovement(mat, qty, prodNo, "MILLS_PROD_IN", null, warehouse, null, remarks);
        }
    }
}

