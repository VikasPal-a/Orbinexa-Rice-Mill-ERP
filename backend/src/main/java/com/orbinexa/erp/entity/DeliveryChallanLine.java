package com.orbinexa.erp.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name = "delivery_challan_lines") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DeliveryChallanLine {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @JsonIgnore @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "dc_id", nullable = false) private DeliveryChallan deliveryChallan;
 @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "material_id", nullable = false) private Material material;
 @Column(nullable = false) private BigDecimal quantity;
 @Column(nullable = false) private BigDecimal rate;
}
