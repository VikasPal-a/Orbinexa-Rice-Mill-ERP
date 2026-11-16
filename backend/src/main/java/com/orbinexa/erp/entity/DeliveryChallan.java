package com.orbinexa.erp.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.*;
@Entity @Table(name = "delivery_challans") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DeliveryChallan {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(name = "dc_no", nullable = false, unique = true) private String dcNo;
 @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "so_id", nullable = false) private SalesOrder salesOrder;
 @Column(name = "delivery_date", nullable = false) private LocalDate deliveryDate;
 @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status;
 @OneToMany(mappedBy = "deliveryChallan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER) @Builder.Default private List<DeliveryChallanLine> lines = new ArrayList<>();
 public enum Status { DELIVERED, INVOICED }
}
