package com.orbinexa.erp.service.impl.support;

import com.orbinexa.erp.exceptions.BusinessRuleException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * SRP Domain Calculator for Weighbridge Net Weight computation and validation.
 * Formula: Net Weight = Gross Weight - Tare Weight.
 */
@Component
public class WeighbridgeCalculator {

    public BigDecimal resolveNetWeight(BigDecimal grossWeight, BigDecimal tareWeight, BigDecimal explicitNetWeight) {
        if (explicitNetWeight != null) {
            if (explicitNetWeight.compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessRuleException("Net weight must be greater than zero");
            }
            return explicitNetWeight;
        }
        if (grossWeight != null && tareWeight != null) {
            if (grossWeight.compareTo(tareWeight) < 0) {
                throw new BusinessRuleException("Gross weight must be greater than tare (empty truck) weight");
            }
            return grossWeight.subtract(tareWeight);
        }
        return null;
    }
}

