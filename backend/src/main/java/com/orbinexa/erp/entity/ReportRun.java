package com.orbinexa.erp.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name = "report_runs") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReportRun {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(name = "run_time") private LocalDateTime runTime;
 @Column(nullable = false) private String username;
 @Column(name = "report_code", nullable = false) private String reportCode;
 @Column(nullable = false) private String status;
 @Column(name = "error_message") private String errorMessage;
}
