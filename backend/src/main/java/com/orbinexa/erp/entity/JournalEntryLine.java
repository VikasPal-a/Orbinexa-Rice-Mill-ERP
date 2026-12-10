package com.orbinexa.erp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(
    name = "journal_entry_lines",
    indexes = {
        @Index(name = "idx_jel_account", columnList = "account_code"),
        @Index(name = "idx_jel_party", columnList = "party_type, party_id")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JournalEntryLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_id", nullable = false)
    private JournalEntry journalEntry;

    @Column(name = "account_code", nullable = false)
    private Integer accountCode;

    @Column(nullable = false)
    private BigDecimal debit;

    @Column(nullable = false)
    private BigDecimal credit;

    @Column(name = "party_type")
    private String partyType;

    @Column(name = "party_id")
    private Long partyId;
}
