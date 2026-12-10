package com.orbinexa.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
    name = "sales_invoices",
    indexes = {
        @Index(name = "idx_si_status_payment", columnList = "status, payment_status"),
        @Index(name = "idx_si_customer_payment", columnList = "customer_id, payment_status"),
        @Index(name = "idx_si_dc", columnList = "dc_id"),
        @Index(name = "idx_si_date", columnList = "invoice_date")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalesInvoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invoice_no", nullable = false, unique = true)
    private String invoiceNo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    private Party customer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "dc_id", nullable = false)
    private DeliveryChallan deliveryChallan;

    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    // GST & Tax Invoice Snapshot Fields
    @Column(name = "customer_gstin")
    private String customerGstin;

    @Column(name = "place_of_supply")
    private String placeOfSupply;

    @Column(name = "supply_type")
    private String supplyType;

    @Column(name = "eway_bill_no")
    private String ewayBillNo;

    @Column(name = "vehicle_number")
    private String vehicleNumber;

    @Column(name = "taxable_amount")
    @Builder.Default
    private BigDecimal taxableAmount = BigDecimal.ZERO;

    @Column(name = "discount_amount")
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "cgst_amount")
    @Builder.Default
    private BigDecimal cgstAmount = BigDecimal.ZERO;

    @Column(name = "sgst_amount")
    @Builder.Default
    private BigDecimal sgstAmount = BigDecimal.ZERO;

    @Column(name = "igst_amount")
    @Builder.Default
    private BigDecimal igstAmount = BigDecimal.ZERO;

    @Column(name = "total_gst_amount")
    @Builder.Default
    private BigDecimal totalGstAmount = BigDecimal.ZERO;

    @Column(name = "freight_charges")
    @Builder.Default
    private BigDecimal freightCharges = BigDecimal.ZERO;

    @Column(name = "round_off")
    @Builder.Default
    private BigDecimal roundOff = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    // Collection / Payment Received tracking (Managed in Finance & Accounts module)
    @Column(name = "paid_amount", nullable = false)
    @Builder.Default
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    @Column(name = "payment_date")
    private LocalDate paymentDate;

    @Column(name = "payment_mode")
    private String paymentMode;

    @Column(name = "payment_ref")
    private String paymentRef;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    public enum Status { POSTED, CANCELLED }
    public enum PaymentStatus { UNPAID, PARTIALLY_PAID, PAID }
}
