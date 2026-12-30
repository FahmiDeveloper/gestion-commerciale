package com.entreprise.gestion.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "stock_movements")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StockMovement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate date;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    // ENTREE / SORTIE
    private String type;

    @Column(precision = 19, scale = 3)
    private BigDecimal quantity = BigDecimal.ZERO;

    private String reason; // ACHAT, VENTE, BL, AVOIR, INVENTAIRE, AJUSTEMENT
    private String reference;
}
