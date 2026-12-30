package com.entreprise.gestion.service;

import com.entreprise.gestion.model.*;
import com.entreprise.gestion.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class SalesService {
    private final SalesDocumentRepository repo;
    private final ClientRepository clientRepository;
    private final ProductRepository productRepository;
    private final StockMovementRepository movementRepository;
    private final CompanySettingsRepository settingsRepository;

    public SalesService(SalesDocumentRepository repo, ClientRepository clientRepository, ProductRepository productRepository,
                        StockMovementRepository movementRepository, CompanySettingsRepository settingsRepository) {
        this.repo = repo;
        this.clientRepository = clientRepository;
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
        this.settingsRepository = settingsRepository;
    }

    public List<SalesDocument> list(DocumentType type) {
        return type == null ? repo.findAll() : repo.findByTypeOrderByDateDesc(type);
    }
    public SalesDocument get(Long id) { return repo.findById(id).orElseThrow(() -> new RuntimeException("Document introuvable")); }

    @Transactional
    public SalesDocument save(SalesDocument doc) {
        if (doc.getDate() == null) doc.setDate(LocalDate.now());
        if (doc.getClient() != null && doc.getClient().getId() != null) {
            doc.setClient(clientRepository.findById(doc.getClient().getId()).orElse(null));
        }
        // attach lines
        for (SalesDocumentLine line : doc.getLines()) {
            line.setDocument(doc);
            if (line.getProduct() != null && line.getProduct().getId() != null) {
                Product p = productRepository.findById(line.getProduct().getId()).orElse(null);
                line.setProduct(p);
                if (line.getDescription() == null && p != null) line.setDescription(p.getDesignation());
                if (line.getTvaRate() == null && p != null) line.setTvaRate(p.getTvaRate());
                if (line.getUnitPriceHt() == null && p != null) line.setUnitPriceHt(p.getSalePriceHt());
            }
            if (line.getQuantity() == null) line.setQuantity(BigDecimal.ZERO);
            if (line.getUnitPriceHt() == null) line.setUnitPriceHt(BigDecimal.ZERO);
            line.setTotalHt(line.getUnitPriceHt().multiply(line.getQuantity()).setScale(3, RoundingMode.HALF_UP));
        }
        computeTotals(doc);
        if (doc.getNumber() == null || doc.getNumber().isBlank()) {
            doc.setNumber(generateNumber(doc.getType()));
        }
        return repo.save(doc);
    }

    private void computeTotals(SalesDocument doc) {
        BigDecimal totalHt = BigDecimal.ZERO;
        BigDecimal totalTva = BigDecimal.ZERO;
        for (SalesDocumentLine l : doc.getLines()) {
            totalHt = totalHt.add(l.getTotalHt());
            BigDecimal rate = l.getTvaRate() == null ? BigDecimal.ZERO : l.getTvaRate();
            totalTva = totalTva.add(l.getTotalHt().multiply(rate).divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
        }
        BigDecimal timbre = doc.getTimbreFiscal() == null ? getDefaultTimbre(doc.getType()) : doc.getTimbreFiscal();
        // Devis/BL often no timbre; invoices do.
        doc.setTotalHt(totalHt.setScale(3, RoundingMode.HALF_UP));
        doc.setTotalTva(totalTva.setScale(3, RoundingMode.HALF_UP));
        doc.setTimbreFiscal(timbre.setScale(3, RoundingMode.HALF_UP));
        BigDecimal ttc = totalHt.add(totalTva).add(timbre);
        doc.setTotalTtc(ttc.setScale(3, RoundingMode.HALF_UP));
        BigDecimal rs = doc.getWithholdingAmount() == null ? BigDecimal.ZERO : doc.getWithholdingAmount();
        if (doc.getWithholdingRate() != null && doc.getWithholdingRate().compareTo(BigDecimal.ZERO) > 0) {
            rs = ttc.subtract(timbre).multiply(doc.getWithholdingRate()).divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP);
            doc.setWithholdingAmount(rs);
        }
        doc.setNetToPay(ttc.subtract(rs).setScale(3, RoundingMode.HALF_UP));
    }

    private BigDecimal getDefaultTimbre(DocumentType type) {
        if (type == DocumentType.FACTURE || type == DocumentType.AVOIR || type == DocumentType.FACTURE_ACHAT) {
            return settingsRepository.findAll().stream().findFirst()
                    .map(CompanySettings::getTimbreFiscal).orElse(new BigDecimal("1.000"));
        }
        return BigDecimal.ZERO;
    }

    private String generateNumber(DocumentType type) {
        String prefix = switch (type) {
            case DEVIS -> "DV";
            case BON_LIVRAISON -> "BL";
            case FACTURE -> "FAC";
            case AVOIR -> "AV";
            default -> "DOC";
        };
        long count = repo.countByType(type) + 1;
        String year = String.valueOf(LocalDate.now().getYear());
        return prefix + "-" + year + "-" + String.format("%05d", count);
    }

    @Transactional
    public SalesDocument validate(Long id) {
        SalesDocument doc = get(id);
        if (doc.getStatus() == DocumentStatus.VALIDATED) return doc;
        // Avoid double stock decrement: if FACTURE was created from a BL, BL already decremented stock.
        boolean skipStockDecrement = false;
        if (doc.getType() == DocumentType.FACTURE && doc.getRelatedDocumentId() != null) {
            SalesDocument related = repo.findById(doc.getRelatedDocumentId()).orElse(null);
            if (related != null && related.getType() == DocumentType.BON_LIVRAISON) {
                skipStockDecrement = true;
            }
        }
        if ((doc.getType() == DocumentType.BON_LIVRAISON || doc.getType() == DocumentType.FACTURE) && !skipStockDecrement) {
            for (SalesDocumentLine line : doc.getLines()) {
                if (line.getProduct() == null) continue;
                Product p = productRepository.findById(line.getProduct().getId()).orElseThrow();
                p.setStockQuantity(p.getStockQuantity().subtract(line.getQuantity()));
                productRepository.save(p);
                movementRepository.save(StockMovement.builder()
                        .date(doc.getDate())
                        .product(p)
                        .type("SORTIE")
                        .quantity(line.getQuantity())
                        .reason(doc.getType().name())
                        .reference(doc.getNumber())
                        .build());
            }
        } else if (doc.getType() == DocumentType.AVOIR) {
            for (SalesDocumentLine line : doc.getLines()) {
                if (line.getProduct() == null) continue;
                Product p = productRepository.findById(line.getProduct().getId()).orElseThrow();
                p.setStockQuantity(p.getStockQuantity().add(line.getQuantity()));
                productRepository.save(p);
                movementRepository.save(StockMovement.builder()
                        .date(doc.getDate())
                        .product(p)
                        .type("ENTREE")
                        .quantity(line.getQuantity())
                        .reason("AVOIR")
                        .reference(doc.getNumber())
                        .build());
            }
        }
        doc.setStatus(DocumentStatus.VALIDATED);
        return repo.save(doc);
    }

    @Transactional
    public SalesDocument convert(Long id, DocumentType targetType) {
        SalesDocument src = get(id);
        SalesDocument copy = new SalesDocument();
        copy.setType(targetType);
        copy.setDate(LocalDate.now());
        copy.setClient(src.getClient());
        copy.setStatus(DocumentStatus.DRAFT);
        copy.setNotes(src.getNotes());
        copy.setRelatedDocumentId(src.getId());
        copy.setWithholdingRate(src.getWithholdingRate());
        for (SalesDocumentLine l : src.getLines()) {
            SalesDocumentLine nl = new SalesDocumentLine();
            nl.setDocument(copy);
            nl.setProduct(l.getProduct());
            nl.setDescription(l.getDescription());
            nl.setQuantity(l.getQuantity());
            nl.setUnitPriceHt(l.getUnitPriceHt());
            nl.setTvaRate(l.getTvaRate());
            nl.setTotalHt(l.getTotalHt());
            copy.getLines().add(nl);
        }
        SalesDocument saved = save(copy);
        src.setStatus(DocumentStatus.CONVERTED);
        repo.save(src);
        return saved;
    }

    @Transactional
    public void delete(Long id) { repo.deleteById(id); }
}

