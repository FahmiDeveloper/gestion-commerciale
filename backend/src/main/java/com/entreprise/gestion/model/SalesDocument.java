package com.entreprise.gestion.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sales_documents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalesDocument {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType type;

    @Column(unique = true)
    private String number;

    private LocalDate date;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    @Enumerated(EnumType.STRING)
    private DocumentStatus status = DocumentStatus.DRAFT;

    @Column(precision = 19, scale = 3)
    private BigDecimal totalHt = BigDecimal.ZERO;

    @Column(precision = 19, scale = 3)
    private BigDecimal totalTva = BigDecimal.ZERO;

    @Column(precision = 19, scale = 3)
    private BigDecimal timbreFiscal = BigDecimal.ZERO;

    @Column(precision = 19, scale = 3)
    private BigDecimal totalTtc = BigDecimal.ZERO;

    @Column(precision = 19, scale = 3)
    private BigDecimal netToPay = BigDecimal.ZERO;

    @Column(precision = 19, scale = 3)
    private BigDecimal withholdingRate = BigDecimal.ZERO;

    @Column(precision = 19, scale = 3)
    private BigDecimal withholdingAmount = BigDecimal.ZERO;

    private String notes;

    private Long relatedDocumentId; // for BL->Facture or Devis->BL/Facture

    private boolean fodec = false;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SalesDocumentLine> lines = new ArrayList<>();
}

