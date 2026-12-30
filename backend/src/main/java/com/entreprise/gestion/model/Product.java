package com.entreprise.gestion.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String reference;

    @Column(nullable = false)
    private String designation;

    private String barcode;
    private String family;
    private String unit;

    @Column(precision = 19, scale = 3)
    private BigDecimal purchasePriceHt = BigDecimal.ZERO;

    @Column(precision = 19, scale = 3)
    private BigDecimal salePriceHt = BigDecimal.ZERO;

    @Column(precision = 5, scale = 2)
    private BigDecimal tvaRate = new BigDecimal("19.00");

    @Column(precision = 19, scale = 3)
    private BigDecimal stockQuantity = BigDecimal.ZERO;

    @Column(precision = 19, scale = 3)
    private BigDecimal minStock = BigDecimal.ZERO;

    private boolean active = true;
}
