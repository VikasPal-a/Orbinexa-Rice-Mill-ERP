package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.controller.WeighbridgeController.GateEntryRequest;
import com.orbinexa.erp.service.AuditService;
import com.orbinexa.erp.service.DocumentSequenceService;
import com.orbinexa.erp.service.WeighbridgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WeighbridgeServiceImpl implements WeighbridgeService {

    private final DocumentSequenceService sequenceService;
    private final AuditService auditService;

    @Override
    public Map<String, Object> createGateEntry(GateEntryRequest req) {
        String gatePassNo = sequenceService.generateNextNumber("GATE", req.getBranchCode(), LocalDate.now());
        auditService.log("Created Gate Pass " + gatePassNo + " for truck " + req.getTruckNumber());

        return Map.of(
                "gatePassNo", gatePassNo,
                "truckNumber", req.getTruckNumber(),
                "driverName", req.getDriverName(),
                "grossWeightKg", req.getGrossWeightKg(),
                "entryTime", LocalDateTime.now(),
                "status", "TRUCK_IN_YARD",
                "message", "Weighbridge gate pass generated successfully"
        );
    }
}

