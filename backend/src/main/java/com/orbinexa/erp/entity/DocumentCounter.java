package com.orbinexa.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "document_counters",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_doc_fy_branch", columnNames = {"doc_type", "financial_year", "branch_code"})
    },
    indexes = {
        @Index(name = "idx_counter_lookup", columnList = "doc_type, financial_year, branch_code")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentCounter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "doc_type", nullable = false, length = 20)
    private String docType;

    @Column(name = "financial_year", nullable = false, length = 10)
    private String financialYear;

    @Column(name = "branch_code", nullable = false, length = 20)
    private String branchCode;

    @Builder.Default
    @Column(name = "last_number", nullable = false)
    private Long lastNumber = 0L;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

