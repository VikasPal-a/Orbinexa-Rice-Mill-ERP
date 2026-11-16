package com.orbinexa.erp.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name = "sales_order_lines") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalesOrderLine {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @JsonIgnore @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "so_id", nullable = false) private SalesOrder salesOrder;
 @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "material_id", nullable = false) private Material material;
 @Column(nullable = false) private BigDecimal quantity;
 @Column(nullable = false) private BigDecimal rate;
}
