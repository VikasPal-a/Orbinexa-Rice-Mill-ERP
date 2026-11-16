package com.orbinexa.erp.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name = "chart_of_accounts") @Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ChartOfAccount {
 @Id private Integer code;
 @Column(nullable = false) private String name;
 @Enumerated(EnumType.STRING) @Column(name = "account_type", nullable = false) private AccountType accountType;
 public enum AccountType { ASSET, LIABILITY, EQUITY, INCOME, EXPENSE }
}
