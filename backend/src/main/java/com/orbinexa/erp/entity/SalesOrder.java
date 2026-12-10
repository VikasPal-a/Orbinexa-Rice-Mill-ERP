package com.orbinexa.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.*;

@Entity
@Table(
    name = "sales_orders",
    indexes = {
        @Index(name = "idx_so_status_date", columnList = "status, order_date"),
        @Index(name = "idx_so_customer_status", columnList = "customer_id, status")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalesOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "so_no", nullable = false, unique = true)
    private String soNo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    private Party customer;

    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;

    // Industry O2C Fields
    @Column(name = "customer_po_no")
    private String customerPoNo;

    @Column(name = "expected_delivery_date")
    private LocalDate expectedDeliveryDate;

    @Column(name = "payment_terms")
    private String paymentTerms;

    @Column(name = "place_of_supply")
    private String placeOfSupply;

    @Column(name = "shipping_address")
    private String shippingAddress;

    @Column(name = "broker_name")
    private String brokerName;

    @Column(name = "freight_terms")
    private String freightTerms;

    @Column(name = "remarks")
    private String remarks;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @OneToMany(mappedBy = "salesOrder", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<SalesOrderLine> lines = new ArrayList<>();

    public enum Status { DRAFT, APPROVED, DELIVERED, CANCELLED }
}
