package com.orbinexa.erp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "audit_logs",
    indexes = {
        @Index(name = "idx_audit_user_time", columnList = "username, event_time"),
        @Index(name = "idx_audit_time", columnList = "event_time")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_time")
    private LocalDateTime eventTime;

    @Column(nullable = false)
    private String username;

    @Column(name = "action_desc", nullable = false)
    private String actionDesc;
}
