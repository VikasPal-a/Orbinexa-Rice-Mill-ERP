package com.orbinexa.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Entity
@Table(
    name = "delivery_challans",
    indexes = {
        @Index(name = "idx_dc_status_date", columnList = "status, delivery_date"),
        @Index(name = "idx_dc_so", columnList = "so_id"),
        @Index(name = "idx_dc_vehicle", columnList = "vehicle_number")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryChallan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dc_no", nullable = false, unique = true)
    private String dcNo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "so_id", nullable = false)
    private SalesOrder salesOrder;

    @Column(name = "delivery_date", nullable = false)
    private LocalDate deliveryDate;

    // Dispatch, Weighbridge & E-Way Bill details
    @Column(name = "vehicle_number")
    private String vehicleNumber;

    @Column(name = "driver_name")
    private String driverName;

    @Column(name = "driver_phone")
    private String driverPhone;

    @Column(name = "transporter_name")
    private String transporterName;

    @Column(name = "lr_number")
    private String lrNumber;

    @Column(name = "eway_bill_no")
    private String ewayBillNo;

    @Column(name = "gross_weight")
    private BigDecimal grossWeight;

    @Column(name = "tare_weight")
    private BigDecimal tareWeight;

    @Column(name = "net_weight")
    private BigDecimal netWeight;

    @Column(name = "bag_count")
    private Integer bagCount;

    @Column(name = "warehouse_name")
    private String warehouseName;

    @Column(name = "remarks")
    private String remarks;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @OneToMany(mappedBy = "deliveryChallan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<DeliveryChallanLine> lines = new ArrayList<>();

    public enum Status { DELIVERED, INVOICED }
}
