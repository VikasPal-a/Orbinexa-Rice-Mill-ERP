package com.orbinexa.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "stock_ledger",
    indexes = {
        @Index(name = "idx_stk_material_qty", columnList = "material_id, quantity_delta"),
        @Index(name = "idx_stk_ref", columnList = "reference_no"),
        @Index(name = "idx_stk_type_date", columnList = "transaction_type, created_at")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockLedger {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Column(name = "quantity_delta", nullable = false)
    private BigDecimal quantityDelta;

    @Column(name = "reference_no", nullable = false)
    private String referenceNo;

    @Column(name = "transaction_type")
    private String transactionType;

    @Column(name = "party_name")
    private String partyName;

    @Column(name = "warehouse_name")
    private String warehouseName;

    @Column(name = "vehicle_number")
    private String vehicleNumber;

    @Column(name = "remarks")
    private String remarks;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
