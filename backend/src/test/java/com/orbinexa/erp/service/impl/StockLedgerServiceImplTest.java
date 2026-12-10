package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.StockAdjustRequest;
import com.orbinexa.erp.entity.Material;
import com.orbinexa.erp.entity.StockLedger;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.repository.MaterialRepository;
import com.orbinexa.erp.repository.StockLedgerRepository;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.util.SequenceGeneratorUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockLedgerServiceImplTest {

    @Mock private MaterialRepository materialRepo;
    @Mock private StockLedgerRepository stockRepo;
    @Mock private SequenceGeneratorUtil seqUtil;
    @Mock private AuditService auditService;

    @InjectMocks
    private StockLedgerServiceImpl stockLedgerService;

    @Test
    void ensureAvailableStockThrowsWhenBalanceInsufficient() {
        when(stockRepo.getBalanceByMaterialId(1L)).thenReturn(new BigDecimal("50.000"));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> stockLedgerService.ensureAvailableStock(1L, new BigDecimal("75.000"), "Not enough stock"));
        assertEquals("Not enough stock", ex.getMessage());
    }

    @Test
    void adjustStockRejectsNegativeResultingStock() {
        Material mat = Material.builder().id(2L).code("MAT-RICE").name("Rice").build();
        when(materialRepo.findById(2L)).thenReturn(Optional.of(mat));
        when(stockRepo.getBalanceByMaterialId(2L)).thenReturn(new BigDecimal("20"));

        StockAdjustRequest req = new StockAdjustRequest();
        req.setMaterialId(2L);
        req.setQuantityDelta(new BigDecimal("-25"));
        req.setReason("Damage");

        assertThrows(BusinessRuleException.class, () -> stockLedgerService.adjustStock(req));
        verify(stockRepo, never()).save(any());
    }

    @Test
    void reverseMovementsSavesNegatedLedgerEntries() {
        Material mat = Material.builder().id(3L).code("MAT-PAD").name("Paddy").build();
        StockLedger orig = StockLedger.builder()
                .material(mat)
                .quantityDelta(new BigDecimal("1000"))
                .referenceNo("PRD-001")
                .transactionType("MILLS_PROD_OUT")
                .warehouseName("Milling Plant")
                .build();
        when(stockRepo.findByReferenceNo("PRD-001")).thenReturn(List.of(orig));

        stockLedgerService.reverseMovements("PRD-001");

        ArgumentCaptor<StockLedger> captor = ArgumentCaptor.forClass(StockLedger.class);
        verify(stockRepo).save(captor.capture());
        StockLedger reversed = captor.getValue();
        assertEquals(new BigDecimal("-1000"), reversed.getQuantityDelta());
        assertEquals("PRD-001-REV", reversed.getReferenceNo());
        assertEquals("REV_MILLS_PROD_OUT", reversed.getTransactionType());
    }
}

