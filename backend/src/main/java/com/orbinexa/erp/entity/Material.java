package com.orbinexa.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(
    name = "materials",
    indexes = {
        @Index(name = "idx_mat_active_name", columnList = "active, name"),
        @Index(name = "idx_mat_category", columnList = "category")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Material {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    private String category;

    @Column(name = "unit_name")
    private String unitName;

    @Column(name = "hsn_code")
    private String hsnCode;

    @Builder.Default
    @Column(name = "standard_rate")
    private BigDecimal standardRate = BigDecimal.ZERO;

    @Builder.Default
    private Boolean active = true;
}
