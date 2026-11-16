package com.orbinexa.erp.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name = "sales_invoices") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalesInvoice {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(name = "invoice_no", nullable = false, unique = true) private String invoiceNo;
 @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "customer_id", nullable = false) private Party customer;
 @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "dc_id", nullable = false) private DeliveryChallan deliveryChallan;
 @Column(name = "invoice_date", nullable = false) private LocalDate invoiceDate;
 @Column(name = "total_amount", nullable = false) private BigDecimal totalAmount;
 @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status;
 public enum Status { POSTED, CANCELLED }
}
