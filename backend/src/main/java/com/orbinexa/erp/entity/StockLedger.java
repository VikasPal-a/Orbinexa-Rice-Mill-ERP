package com.orbinexa.erp.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name = "stock_ledger") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StockLedger {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "material_id", nullable = false) private Material material;
 @Column(name = "quantity_delta", nullable = false) private BigDecimal quantityDelta;
 @Column(name = "reference_no", nullable = false) private String referenceNo;
 @Column(name = "created_at") private LocalDateTime createdAt;
}
