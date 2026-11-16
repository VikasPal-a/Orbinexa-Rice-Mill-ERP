package com.orbinexa.erp.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name = "units") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Unit {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(nullable = false, unique = true) private String code;
 @Column(nullable = false) private String name;
 private Boolean active = true;
}
