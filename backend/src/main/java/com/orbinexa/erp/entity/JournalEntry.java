package com.orbinexa.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.*;

@Entity
@Table(
    name = "journal_entries",
    indexes = {
        @Index(name = "idx_je_source_status", columnList = "source_type, source_id, status"),
        @Index(name = "idx_je_status_date", columnList = "status, entry_date"),
        @Index(name = "idx_je_date", columnList = "entry_date")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JournalEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "jv_no", nullable = false, unique = true)
    private String jvNo;

    @Column(name = "source_type", nullable = false)
    private String sourceType;

    @Column(name = "source_id", nullable = false)
    private Long sourceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    @OneToMany(mappedBy = "journalEntry", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<JournalEntryLine> lines = new ArrayList<>();

    public enum Status { POSTED, REVERSED, REVERSAL }
}
