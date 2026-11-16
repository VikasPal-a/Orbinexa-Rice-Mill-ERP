package com.orbinexa.erp.entity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name = "vouchers") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Voucher {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(name = "voucher_no", nullable = false, unique = true) private String voucherNo;
 @Enumerated(EnumType.STRING) @Column(name = "voucher_type", nullable = false) private VoucherType voucherType;
 @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "party_id", nullable = false) private Party party;
 @Column(nullable = false) private BigDecimal amount;
 @Enumerated(EnumType.STRING) @Column(name = "payment_mode", nullable = false) private PaymentMode paymentMode;
 @Column(name = "voucher_date", nullable = false) private LocalDate voucherDate;
 @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status;
 public enum VoucherType { PAYMENT, RECEIPT }
 public enum PaymentMode { CASH, BANK }
 public enum Status { POSTED, CANCELLED }
}
