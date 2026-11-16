package com.orbinexa.erp.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name = "report_definitions") @Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ReportDefinition {
 @Id private String code;
 @Column(nullable = false) private String name;
 @Column(name = "dataset_key", nullable = false) private String datasetKey;
}
