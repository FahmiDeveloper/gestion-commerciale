package com.entreprise.gestion.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "suppliers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Supplier {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String matriculeFiscal;
    private String address;
    private String phone;
    private String email;
    private String rib;
    private String paymentTerms;

    private boolean active = true;
}
