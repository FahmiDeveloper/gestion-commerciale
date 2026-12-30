package com.entreprise.gestion.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "payments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate date;

    @Enumerated(EnumType.STRING)
    private PaymentMethod method;

    @Column(precision = 19, scale = 3)
    private BigDecimal amount = BigDecimal.ZERO;

    // CLIENT or SUPPLIER
    private String partyType;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne
    @JoinColumn(name = "sales_document_id")
    private SalesDocument salesDocument;

    @ManyToOne
    @JoinColumn(name = "purchase_document_id")
    private PurchaseDocument purchaseDocument;

    @Column(precision = 5, scale = 2)
    private BigDecimal withholdingRate = BigDecimal.ZERO;

    @Column(precision = 19, scale = 3)
    private BigDecimal withholdingAmount = BigDecimal.ZERO;

    private String reference; // cheque number, etc.
    private String notes;
    private String status; // RECU, REMIS, ENCAISSE, IMPAYE
}
