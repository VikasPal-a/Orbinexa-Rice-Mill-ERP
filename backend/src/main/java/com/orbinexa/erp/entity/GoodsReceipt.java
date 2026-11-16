package com.orbinexa.erp.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.*;
@Entity @Table(name = "goods_receipts") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GoodsReceipt {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(name = "grn_no", nullable = false, unique = true) private String grnNo;
 @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "po_id", nullable = false) private PurchaseOrder purchaseOrder;
 @Column(name = "receipt_date", nullable = false) private LocalDate receiptDate;
 @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status;
 @OneToMany(mappedBy = "goodsReceipt", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER) @Builder.Default private List<GoodsReceiptLine> lines = new ArrayList<>();
 public enum Status { QC_PENDING, ACCEPTED, REJECTED, INVOICED }
}
