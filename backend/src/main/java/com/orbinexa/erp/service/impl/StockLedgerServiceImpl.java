package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.PagedResponse;
import com.orbinexa.erp.dto.ErpDtos.StockAdjustRequest;
import com.orbinexa.erp.entity.Material;
import com.orbinexa.erp.entity.StockLedger;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.exceptions.ResourceNotFoundException;
import com.orbinexa.erp.repository.MaterialRepository;
import com.orbinexa.erp.repository.StockLedgerRepository;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.service.StockLedgerService;
import com.orbinexa.erp.util.PaginationUtil;
import com.orbinexa.erp.util.SequenceGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StockLedgerServiceImpl implements StockLedgerService {

    private final MaterialRepository materialRepo;
    private final StockLedgerRepository stockRepo;
    private final SequenceGeneratorUtil seqUtil;
    private final AuditService auditService;

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getCurrentStockSummary() {
        Map<Long, BigDecimal> balancesByMaterialId = new HashMap<>();
        for (Object[] row : stockRepo.getAllMaterialBalances()) {
            balancesByMaterialId.put((Long) row[0], (BigDecimal) row[1]);
        }

        List<Map<String, Object>> res = new ArrayList<>();
        for (Material m : materialRepo.findAll()) {
            Map<String, Object> map = new HashMap<>();
            map.put("materialId", m.getId());
            map.put("code", m.getCode());
            map.put("name", m.getName());
            map.put("unit", m.getUnitName());
            map.put("balance", balancesByMaterialId.getOrDefault(m.getId(), BigDecimal.ZERO));
            res.add(map);
        }
        return res;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockLedger> getRecentStockLedger() {
        return stockRepo.findTop30ByOrderByIdDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<StockLedger> getStockLedgerPaged(int page, int size, String search, String transactionType, Long materialId) {
        return PagedResponse.of(stockRepo.findPaged(
                PaginationUtil.normalizeSearch(transactionType),
                materialId,
                PaginationUtil.normalizeSearch(search),
                PaginationUtil.of(page, size)
        ));
    }

    @Override
    @Transactional
    public void adjustStock(StockAdjustRequest req) {
        Material mat = materialRepo.findById(req.getMaterialId())
                .orElseThrow(() -> new ResourceNotFoundException("Material not found"));
        BigDecimal current = stockRepo.getBalanceByMaterialId(mat.getId());
        if (current.add(req.getQuantityDelta()).compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Stock cannot go below zero");
        }
        recordMovement(
                mat,
                req.getQuantityDelta(),
                seqUtil.nextNumber("ADJ"),
                "MANUAL_ADJ",
                null,
                "Main Warehouse",
                null,
                req.getReason()
        );
        auditService.log("Adjusted stock for " + mat.getName() + " by " + req.getQuantityDelta() + " (" + req.getReason() + ")");
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getAvailableBalance(Long materialId) {
        return stockRepo.getBalanceByMaterialId(materialId);
    }

    @Override
    @Transactional(readOnly = true)
    public void ensureAvailableStock(Long materialId, BigDecimal requiredQty, String insufficientMessage) {
        BigDecimal current = stockRepo.getBalanceByMaterialId(materialId);
        if (current.compareTo(requiredQty) < 0) {
            throw new BusinessRuleException(insufficientMessage);
        }
    }

    @Override
    @Transactional
    public void recordMovement(
            Material material,
            BigDecimal quantityDelta,
            String referenceNo,
            String transactionType,
            String partyName,
            String warehouseName,
            String vehicleNumber,
            String remarks
    ) {
        stockRepo.save(StockLedger.builder()
                .material(material)
                .quantityDelta(quantityDelta)
                .referenceNo(referenceNo)
                .transactionType(transactionType)
                .partyName(partyName)
                .warehouseName(warehouseName)
                .vehicleNumber(vehicleNumber)
                .remarks(remarks)
                .createdAt(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional
    public void reverseMovements(String referenceNo) {
        for (StockLedger s : stockRepo.findByReferenceNo(referenceNo)) {
            stockRepo.save(StockLedger.builder()
                    .material(s.getMaterial())
                    .quantityDelta(s.getQuantityDelta().negate())
                    .referenceNo(referenceNo + "-REV")
                    .transactionType(s.getTransactionType() != null ? "REV_" + s.getTransactionType() : null)
                    .partyName(s.getPartyName())
                    .warehouseName(s.getWarehouseName())
                    .vehicleNumber(s.getVehicleNumber())
                    .remarks("Reversal of " + referenceNo)
                    .createdAt(LocalDateTime.now())
                    .build());
        }
    }
}

