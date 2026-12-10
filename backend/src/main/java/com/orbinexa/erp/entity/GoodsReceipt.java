package com.orbinexa.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Entity
@Table(
    name = "goods_receipts",
    indexes = {
        @Index(name = "idx_grn_status_date", columnList = "status, receipt_date"),
        @Index(name = "idx_grn_po", columnList = "po_id"),
        @Index(name = "idx_grn_truck", columnList = "truck_number")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoodsReceipt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "grn_no", nullable = false, unique = true)
    private String grnNo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "po_id", nullable = false)
    private PurchaseOrder purchaseOrder;

    @Column(name = "receipt_date", nullable = false)
    private LocalDate receiptDate;

    // Weighbridge & Truck details
    @Column(name = "truck_number")
    private String truckNumber;

    @Column(name = "gross_weight")
    private BigDecimal grossWeight;

    @Column(name = "tare_weight")
    private BigDecimal tareWeight;

    @Column(name = "net_weight")
    private BigDecimal netWeight;

    @Column(name = "bag_count")
    private Integer bagCount;

    @Column(name = "remarks")
    private String remarks;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @OneToMany(mappedBy = "goodsReceipt", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<GoodsReceiptLine> lines = new ArrayList<>();

    public enum Status { QC_PENDING, ACCEPTED, REJECTED, INVOICED }
}
