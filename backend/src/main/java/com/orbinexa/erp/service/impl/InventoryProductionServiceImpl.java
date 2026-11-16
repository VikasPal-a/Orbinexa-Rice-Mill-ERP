package com.orbinexa.erp.service.impl;
import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.exceptions.*;
import com.orbinexa.erp.repository.*;
import com.orbinexa.erp.service.*;
import com.orbinexa.erp.util.SequenceGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Service @RequiredArgsConstructor
public class InventoryProductionServiceImpl implements InventoryProductionService {
    private final MaterialRepository materialRepo; private final StockLedgerRepository stockRepo;
    private final ProductionOrderRepository prodRepo; private final SequenceGeneratorUtil seqUtil; private final AuditService auditService;

    @Override public List<Map<String, Object>> getCurrentStockSummary() {
        return materialRepo.findAll().stream().map(m -> {
            Map<String, Object> map = new HashMap<>();
            map.put("materialId", m.getId()); map.put("code", m.getCode()); map.put("name", m.getName());
            map.put("unit", m.getUnitName()); map.put("balance", stockRepo.getBalanceByMaterialId(m.getId()));
            return map;
        }).toList();
    }
    @Override public List<StockLedger> getRecentStockLedger() { return stockRepo.findTop30ByOrderByIdDesc(); }

    @Override @Transactional public void adjustStock(StockAdjustRequest req) {
        Material mat = materialRepo.findById(req.getMaterialId()).orElseThrow();
        BigDecimal current = stockRepo.getBalanceByMaterialId(mat.getId());
        if (current.add(req.getQuantityDelta()).compareTo(BigDecimal.ZERO) < 0) throw new BusinessRuleException("Stock cannot go below zero");
        stockRepo.save(StockLedger.builder().material(mat).quantityDelta(req.getQuantityDelta()).referenceNo(seqUtil.nextNumber("ADJ")).createdAt(LocalDateTime.now()).build());
    }

    @Override @Transactional public ProductionOrder createProductionOrder(ProductionRequest req) {
        Material paddy = materialRepo.findByName("Paddy").orElseThrow();
        Material rice = materialRepo.findByName("Rice").orElseThrow();
        Material bran = materialRepo.findByName("Bran").orElseThrow();
        Material husk = materialRepo.findByName("Husk").orElseThrow();
        if (req.getRiceQty().add(req.getBranQty()).add(req.getHuskQty()).compareTo(req.getPaddyQty()) > 0) throw new BusinessRuleException("Output cannot exceed paddy");
        if (stockRepo.getBalanceByMaterialId(paddy.getId()).compareTo(req.getPaddyQty()) < 0) throw new BusinessRuleException("Not enough paddy");

        String prodNo = seqUtil.nextNumber("PRD");
        stockRepo.save(StockLedger.builder().material(paddy).quantityDelta(req.getPaddyQty().negate()).referenceNo(prodNo).createdAt(LocalDateTime.now()).build());
        if (req.getRiceQty().compareTo(BigDecimal.ZERO) > 0) stockRepo.save(StockLedger.builder().material(rice).quantityDelta(req.getRiceQty()).referenceNo(prodNo).createdAt(LocalDateTime.now()).build());
        if (req.getBranQty().compareTo(BigDecimal.ZERO) > 0) stockRepo.save(StockLedger.builder().material(bran).quantityDelta(req.getBranQty()).referenceNo(prodNo).createdAt(LocalDateTime.now()).build());
        if (req.getHuskQty().compareTo(BigDecimal.ZERO) > 0) stockRepo.save(StockLedger.builder().material(husk).quantityDelta(req.getHuskQty()).referenceNo(prodNo).createdAt(LocalDateTime.now()).build());

        ProductionOrder saved = prodRepo.save(ProductionOrder.builder().prodNo(prodNo).prodDate(LocalDate.now()).paddyQty(req.getPaddyQty()).riceQty(req.getRiceQty()).branQty(req.getBranQty()).huskQty(req.getHuskQty()).status(ProductionOrder.Status.DONE).build());
        auditService.log("Production " + prodNo);
        return saved;
    }

    @Override @Transactional public void cancelProductionOrder(Long id) {
        ProductionOrder prd = prodRepo.findById(id).orElseThrow();
        if (prd.getStatus() != ProductionOrder.Status.DONE) throw new BusinessRuleException("Already cancelled");
        for (StockLedger s : stockRepo.findByReferenceNo(prd.getProdNo())) {
            stockRepo.save(StockLedger.builder().material(s.getMaterial()).quantityDelta(s.getQuantityDelta().negate()).referenceNo(prd.getProdNo() + "-REV").createdAt(LocalDateTime.now()).build());
        }
        prd.setStatus(ProductionOrder.Status.CANCELLED); prodRepo.save(prd);
    }
    @Override public List<ProductionOrder> getAllProductionOrders() { return prodRepo.findAll(); }
}
