package com.orbinexa.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
    name = "vouchers",
    indexes = {
        @Index(name = "idx_vch_party_status", columnList = "party_id, status"),
        @Index(name = "idx_vch_type_status_date", columnList = "voucher_type, status, voucher_date"),
        @Index(name = "idx_vch_date", columnList = "voucher_date")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Voucher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "voucher_no", nullable = false, unique = true)
    private String voucherNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "voucher_type", nullable = false)
    private VoucherType voucherType;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_mode", nullable = false)
    private PaymentMode paymentMode;

    @Column(name = "voucher_date", nullable = false)
    private LocalDate voucherDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    public enum VoucherType { PAYMENT, RECEIPT }

    /**
     * Open/Closed enum mapping each payment mode directly to its GL Cash/Bank account code.
     */
    public enum PaymentMode {
        CASH(1000),
        BANK(1100),
        CHEQUE(1100),
        UPI(1100);

        private final int glAccountCode;

        PaymentMode(int glAccountCode) {
            this.glAccountCode = glAccountCode;
        }

        public int getGlAccountCode() {
            return glAccountCode;
        }
    }

    public enum Status { POSTED, CANCELLED }
}
