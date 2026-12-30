package com.entreprise.gestion.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchase_documents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PurchaseDocument {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType type; // COMMANDE_FOURNISSEUR, BON_RECEPTION, FACTURE_ACHAT

    @Column(unique = true)
    private String number;

    private LocalDate date;

    @ManyToOne
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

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

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PurchaseDocumentLine> lines = new ArrayList<>();
}
