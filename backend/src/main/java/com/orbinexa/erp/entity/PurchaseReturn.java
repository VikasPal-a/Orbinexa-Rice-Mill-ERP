package com.orbinexa.erp.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name = "purchase_returns") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PurchaseReturn {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(name = "return_no", nullable = false, unique = true) private String returnNo;
 @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "invoice_id", nullable = false) private PurchaseInvoice purchaseInvoice;
 @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "material_id", nullable = false) private Material material;
 @Column(nullable = false) private BigDecimal quantity;
 @Column(nullable = false) private BigDecimal amount;
 @Column(name = "return_date", nullable = false) private LocalDate returnDate;
}
