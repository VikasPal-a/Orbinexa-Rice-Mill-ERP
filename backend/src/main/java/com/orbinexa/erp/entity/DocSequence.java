package com.orbinexa.erp.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name = "doc_sequences") @Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class DocSequence {
 @Id private String prefix;
 @Column(name = "current_val", nullable = false) private Long currentVal;
}
