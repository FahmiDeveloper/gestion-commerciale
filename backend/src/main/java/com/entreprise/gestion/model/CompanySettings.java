package com.entreprise.gestion.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "company_settings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CompanySettings {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String address;
    private String phone;
    private String email;
    private String matriculeFiscal;
    private String rne;
    private String rib;
    private String logoPath;
    @Column(precision = 19, scale = 3)
    private BigDecimal timbreFiscal = new BigDecimal("1.000");
    @Column(precision = 5, scale = 2)
    private BigDecimal defaultWithholdingRate = new BigDecimal("1.00");
}
