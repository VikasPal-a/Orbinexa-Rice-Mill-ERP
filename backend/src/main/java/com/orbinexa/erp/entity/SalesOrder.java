package com.orbinexa.erp.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.*;
@Entity @Table(name = "sales_orders") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalesOrder {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(name = "so_no", nullable = false, unique = true) private String soNo;
 @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "customer_id", nullable = false) private Party customer;
 @Column(name = "order_date", nullable = false) private LocalDate orderDate;
 @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status;
 @OneToMany(mappedBy = "salesOrder", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER) @Builder.Default private List<SalesOrderLine> lines = new ArrayList<>();
 public enum Status { DRAFT, APPROVED, DELIVERED, CANCELLED }
}
