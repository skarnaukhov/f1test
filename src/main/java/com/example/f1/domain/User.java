package com.example.f1.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@ToString
public class User {
    @Id
    private String id;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;
}
