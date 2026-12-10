package com.orbinexa.erp.service.impl.support;

import com.orbinexa.erp.dto.ErpDtos.GrnLineUpdateRequest;
import com.orbinexa.erp.dto.ErpDtos.OrderLineRequest;
import com.orbinexa.erp.entity.*;
import com.orbinexa.erp.exceptions.ResourceNotFoundException;
import com.orbinexa.erp.repository.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * SRP Domain Assembler for PO and GRN lines, eliminating duplicate material lookup loops.
 */
@Component
@RequiredArgsConstructor
public class ProcurementLineAssembler {

    private final MaterialRepository materialRepo;

    public void populateOrderLines(PurchaseOrder po, List<OrderLineRequest> lineRequests) {
        po.getLines().clear();
        for (OrderLineRequest l : lineRequests) {
            Material mat = materialRepo.findById(l.getMaterialId())
                    .orElseThrow(() -> new ResourceNotFoundException("Material not found"));
            po.getLines().add(PurchaseOrderLine.builder()
                    .purchaseOrder(po)
                    .material(mat)
                    .quantity(l.getQuantity())
                    .rate(l.getRate())
                    .build());
        }
    }

    public void populateGrnLinesFromRequest(GoodsReceipt grn, List<GrnLineUpdateRequest> lineRequests) {
        grn.getLines().clear();
        for (GrnLineUpdateRequest l : lineRequests) {
            Material mat = materialRepo.findById(l.getMaterialId())
                    .orElseThrow(() -> new ResourceNotFoundException("Material not found"));
            grn.getLines().add(GoodsReceiptLine.builder()
                    .goodsReceipt(grn)
                    .material(mat)
                    .quantity(l.getQuantity())
                    .rate(l.getRate())
                    .build());
        }
    }

    public void populateGrnLinesFromOrder(GoodsReceipt grn, PurchaseOrder po, BigDecimal netWeight) {
        grn.getLines().clear();
        for (PurchaseOrderLine l : po.getLines()) {
            BigDecimal qty = (netWeight != null && po.getLines().size() == 1) ? netWeight : l.getQuantity();
            grn.getLines().add(GoodsReceiptLine.builder()
                    .goodsReceipt(grn)
                    .material(l.getMaterial())
                    .quantity(qty)
                    .rate(l.getRate())
                    .build());
        }
    }
}

