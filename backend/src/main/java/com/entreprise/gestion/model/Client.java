package com.entreprise.gestion.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "clients")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Client {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String type; // PARTICULIER / PROFESSIONNEL
    private String matriculeFiscal;
    private String address;
    private String phone;
    private String email;

    @Column(precision = 19, scale = 3)
    private java.math.BigDecimal creditLimit = java.math.BigDecimal.ZERO;

    private boolean active = true;
}
