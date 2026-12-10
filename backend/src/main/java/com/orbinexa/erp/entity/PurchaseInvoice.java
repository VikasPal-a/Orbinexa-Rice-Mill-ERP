package com.orbinexa.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
    name = "purchase_invoices",
    indexes = {
        @Index(name = "idx_pi_status_payment", columnList = "status, payment_status"),
        @Index(name = "idx_pi_supplier_payment", columnList = "supplier_id, payment_status"),
        @Index(name = "idx_pi_grn", columnList = "grn_id"),
        @Index(name = "idx_pi_date", columnList = "invoice_date")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseInvoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invoice_no", nullable = false, unique = true)
    private String invoiceNo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Party supplier;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "grn_id", nullable = false)
    private GoodsReceipt goodsReceipt;

    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;

    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    // Payment tracking fields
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

    public enum Status { PENDING_APPROVAL, APPROVED, POSTED, CANCELLED }
    public enum PaymentStatus { UNPAID, PARTIALLY_PAID, PAID }
}
