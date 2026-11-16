package com.orbinexa.erp.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name = "materials") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Material {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(nullable = false, unique = true) private String code;
 @Column(nullable = false) private String name;
 private String category;
 @Column(name = "unit_name") private String unitName;
 @Column(name = "hsn_code") private String hsnCode;
 @Column(name = "standard_rate") private BigDecimal standardRate;
 private Boolean active = true;
}
