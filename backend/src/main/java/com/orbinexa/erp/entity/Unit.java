package com.orbinexa.erp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "units",
    indexes = {
        @Index(name = "idx_unit_active_name", columnList = "active, name")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Unit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 50)
    private String name;

    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;
}
