package com.orbinexa.erp.service.impl.support;

import com.orbinexa.erp.entity.DeliveryChallanLine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * SRP & OCP Tax Engine for Rice Mill GST Calculations.
 * Splits tax into CGST + SGST (Intra-State) or IGST (Inter-State) based on Place of Supply vs Mill State.
 */
@Component
public class GstCalculator {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal TWO = new BigDecimal("2");

    @Value("${app.erp.mill-state:Uttar Pradesh}")
    private String millState;

    public record GstBreakdown(
            String supplyType,
            BigDecimal discountAmount,
            BigDecimal taxableAmount,
            BigDecimal cgstAmount,
            BigDecimal sgstAmount,
            BigDecimal igstAmount,
            BigDecimal totalGstAmount,
            BigDecimal freightCharges,
            BigDecimal roundOff,
            BigDecimal grandTotal
    ) {}

    public GstBreakdown computeInvoiceTotals(
            List<DeliveryChallanLine> lines,
            String placeOfSupply,
            BigDecimal freightCharges) {

        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal totalTaxable = BigDecimal.ZERO;
        BigDecimal totalGst = BigDecimal.ZERO;

        for (DeliveryChallanLine l : lines) {
            BigDecimal gross = l.getQuantity().multiply(l.getRate());
            BigDecimal discPct = l.getDiscountPercent() != null ? l.getDiscountPercent() : BigDecimal.ZERO;
            BigDecimal discAmt = gross.multiply(discPct).divide(HUNDRED, 2, RoundingMode.HALF_UP);
            BigDecimal taxable = gross.subtract(discAmt);

            BigDecimal gstPct = l.getGstRate() != null ? l.getGstRate() : BigDecimal.ZERO;
            BigDecimal gstAmt = taxable.multiply(gstPct).divide(HUNDRED, 2, RoundingMode.HALF_UP);

            totalDiscount = totalDiscount.add(discAmt);
            totalTaxable = totalTaxable.add(taxable);
            totalGst = totalGst.add(gstAmt);
        }

        boolean isIntraState = placeOfSupply == null || placeOfSupply.isBlank()
                || placeOfSupply.trim().equalsIgnoreCase(millState.trim());

        BigDecimal cgst = BigDecimal.ZERO;
        BigDecimal sgst = BigDecimal.ZERO;
        BigDecimal igst = BigDecimal.ZERO;

        if (isIntraState) {
            cgst = totalGst.divide(TWO, 2, RoundingMode.HALF_UP);
            sgst = totalGst.subtract(cgst);
        } else {
            igst = totalGst;
        }

        BigDecimal freight = freightCharges != null ? freightCharges.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        BigDecimal rawTotal = totalTaxable.add(totalGst).add(freight);
        BigDecimal roundedTotal = rawTotal.setScale(0, RoundingMode.HALF_UP).setScale(2, RoundingMode.UNNECESSARY);
        BigDecimal roundOff = roundedTotal.subtract(rawTotal);

        return new GstBreakdown(
                isIntraState ? "INTRA_STATE" : "INTER_STATE",
                totalDiscount.setScale(2, RoundingMode.HALF_UP),
                totalTaxable.setScale(2, RoundingMode.HALF_UP),
                cgst.setScale(2, RoundingMode.HALF_UP),
                sgst.setScale(2, RoundingMode.HALF_UP),
                igst.setScale(2, RoundingMode.HALF_UP),
                totalGst.setScale(2, RoundingMode.HALF_UP),
                freight,
                roundOff.setScale(2, RoundingMode.HALF_UP),
                roundedTotal
        );
    }
}
