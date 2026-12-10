package com.orbinexa.erp.controller;

import com.orbinexa.erp.service.WeighbridgeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Controller demonstrating high-concurrency Gate Entry / Weighbridge slip creation
 * for paddy trucks arriving from Mandis and Farmers.
 */
@RestController
@RequestMapping("/api/weighbridge")
@RequiredArgsConstructor
public class WeighbridgeController {

    private final WeighbridgeService weighbridgeService;

    @Data
    public static class GateEntryRequest {
        @NotBlank(message = "Truck number is required")
        private String truckNumber;

        @NotBlank(message = "Driver name is required")
        private String driverName;

        @NotNull(message = "Supplier ID is required")
        private Long supplierId;

        @NotNull(message = "Gross weight is required")
        @DecimalMin(value = "0.01", message = "Gross weight must be greater than zero")
        private BigDecimal grossWeightKg;

        private String branchCode; // Optional: defaults to "M01" if omitted
    }

    /**
     * Endpoint for concurrent truck gate arrivals.
     * Generates: GATE/{FINANCIAL_YEAR}/{BRANCH_CODE}/{00001}
     * Example: GATE/26-27/M01/00001
     */
    @PostMapping("/gate-entry")
    @PreAuthorize("hasAuthority('PERM_GRN')")
    public ResponseEntity<Map<String, Object>> createGateEntry(@Valid @RequestBody GateEntryRequest req) {
        return ResponseEntity.ok(weighbridgeService.createGateEntry(req));
    }
}

