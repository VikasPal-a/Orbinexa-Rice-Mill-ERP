package com.orbinexa.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
    name = "production_orders",
    indexes = {
        @Index(name = "idx_prd_status_date", columnList = "status, prod_date")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductionOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "prod_no", nullable = false, unique = true)
    private String prodNo;

    @Column(name = "prod_date", nullable = false)
    private LocalDate prodDate;

    @Column(name = "paddy_qty", nullable = false)
    private BigDecimal paddyQty;

    @Column(name = "rice_qty", nullable = false)
    private BigDecimal riceQty;

    @Column(name = "bran_qty", nullable = false)
    private BigDecimal branQty;

    @Column(name = "husk_qty", nullable = false)
    private BigDecimal huskQty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    public enum Status { DONE, CANCELLED }
}
