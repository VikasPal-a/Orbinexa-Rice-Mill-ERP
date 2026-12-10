package com.orbinexa.erp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "categories",
    indexes = {
        @Index(name = "idx_cat_active_name", columnList = "active, name")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 255)
    private String description;

    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;
}
