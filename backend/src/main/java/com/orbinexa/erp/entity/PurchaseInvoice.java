package com.orbinexa.erp.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name = "purchase_invoices") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PurchaseInvoice {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(name = "invoice_no", nullable = false, unique = true) private String invoiceNo;
 @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "supplier_id", nullable = false) private Party supplier;
 @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "grn_id", nullable = false) private GoodsReceipt goodsReceipt;
 @Column(name = "invoice_date", nullable = false) private LocalDate invoiceDate;
 @Column(name = "total_amount", nullable = false) private BigDecimal totalAmount;
 @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status;
 public enum Status { POSTED, CANCELLED }
}
