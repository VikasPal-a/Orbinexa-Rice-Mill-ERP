package com.orbinexa.erp.service;

import com.orbinexa.erp.controller.WeighbridgeController.GateEntryRequest;

import java.util.Map;

/**
 * SRP service contract for Weighbridge Gate Entry operations.
 */
public interface WeighbridgeService {
    Map<String, Object> createGateEntry(GateEntryRequest req);
}

