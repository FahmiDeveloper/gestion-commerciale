package com.entreprise.gestion.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "sales_document_lines")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalesDocumentLine {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id")
    @JsonIgnore
    private SalesDocument document;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private String description;

    @Column(precision = 19, scale = 3)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(precision = 19, scale = 3)
    private BigDecimal unitPriceHt = BigDecimal.ZERO;

    @Column(precision = 5, scale = 2)
    private BigDecimal tvaRate = BigDecimal.ZERO;

    @Column(precision = 19, scale = 3)
    private BigDecimal totalHt = BigDecimal.ZERO;
}
