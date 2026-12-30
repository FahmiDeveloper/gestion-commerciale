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
public class PurchaseService {
    private final PurchaseDocumentRepository repo;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final StockMovementRepository movementRepository;
    private final CompanySettingsRepository settingsRepository;

    public PurchaseService(PurchaseDocumentRepository repo, SupplierRepository supplierRepository, ProductRepository productRepository,
                           StockMovementRepository movementRepository, CompanySettingsRepository settingsRepository) {
        this.repo = repo;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
        this.settingsRepository = settingsRepository;
    }

    public List<PurchaseDocument> list(DocumentType type) {
        return type == null ? repo.findAll() : repo.findByTypeOrderByDateDesc(type);
    }
    public PurchaseDocument get(Long id) { return repo.findById(id).orElseThrow(() -> new RuntimeException("Document introuvable")); }

    @Transactional
    public PurchaseDocument save(PurchaseDocument doc) {
        if (doc.getDate() == null) doc.setDate(LocalDate.now());
        if (doc.getSupplier() != null && doc.getSupplier().getId() != null) {
            doc.setSupplier(supplierRepository.findById(doc.getSupplier().getId()).orElse(null));
        }
        for (PurchaseDocumentLine line : doc.getLines()) {
            line.setDocument(doc);
            if (line.getProduct() != null && line.getProduct().getId() != null) {
                Product p = productRepository.findById(line.getProduct().getId()).orElse(null);
                line.setProduct(p);
                if (line.getDescription() == null && p != null) line.setDescription(p.getDesignation());
                if (line.getTvaRate() == null && p != null) line.setTvaRate(p.getTvaRate());
                if (line.getUnitPriceHt() == null && p != null) line.setUnitPriceHt(p.getPurchasePriceHt());
            }
            if (line.getQuantity() == null) line.setQuantity(BigDecimal.ZERO);
            if (line.getUnitPriceHt() == null) line.setUnitPriceHt(BigDecimal.ZERO);
            line.setTotalHt(line.getUnitPriceHt().multiply(line.getQuantity()).setScale(3, RoundingMode.HALF_UP));
        }
        computeTotals(doc);
        if (doc.getNumber() == null || doc.getNumber().isBlank()) doc.setNumber(generateNumber(doc.getType()));
        return repo.save(doc);
    }

    private void computeTotals(PurchaseDocument doc) {
        BigDecimal totalHt = BigDecimal.ZERO;
        BigDecimal totalTva = BigDecimal.ZERO;
        for (PurchaseDocumentLine l : doc.getLines()) {
            totalHt = totalHt.add(l.getTotalHt());
            BigDecimal rate = l.getTvaRate() == null ? BigDecimal.ZERO : l.getTvaRate();
            totalTva = totalTva.add(l.getTotalHt().multiply(rate).divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
        }
        BigDecimal timbre = doc.getTimbreFiscal() == null ? settingsRepository.findAll().stream().findFirst()
                .map(CompanySettings::getTimbreFiscal).orElse(new BigDecimal("1.000")) : doc.getTimbreFiscal();
        if (doc.getType() == DocumentType.BON_RECEPTION || doc.getType() == DocumentType.COMMANDE_FOURNISSEUR) timbre = BigDecimal.ZERO;
        doc.setTotalHt(totalHt.setScale(3, RoundingMode.HALF_UP));
        doc.setTotalTva(totalTva.setScale(3, RoundingMode.HALF_UP));
        doc.setTimbreFiscal(timbre.setScale(3, RoundingMode.HALF_UP));
        BigDecimal ttc = totalHt.add(totalTva).add(timbre);
        doc.setTotalTtc(ttc.setScale(3, RoundingMode.HALF_UP));
        BigDecimal rs = doc.getWithholdingAmount() == null ? BigDecimal.ZERO : doc.getWithholdingAmount();
        if (doc.getWithholdingRate() != null && doc.getWithholdingRate().compareTo(BigDecimal.ZERO) > 0) {
            rs = totalHt.multiply(doc.getWithholdingRate()).divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP);
            doc.setWithholdingAmount(rs);
        }
        doc.setNetToPay(ttc.subtract(rs).setScale(3, RoundingMode.HALF_UP));
    }

    private String generateNumber(DocumentType type) {
        String prefix = switch (type) {
            case COMMANDE_FOURNISSEUR -> "BCF";
            case BON_RECEPTION -> "BR";
            case FACTURE_ACHAT -> "FA";
            default -> "ACH";
        };
        long count = repo.count() + 1;
        String year = String.valueOf(LocalDate.now().getYear());
        return prefix + "-" + year + "-" + String.format("%05d", count);
    }

    @Transactional
    public PurchaseDocument validate(Long id) {
        PurchaseDocument doc = get(id);
        if (doc.getStatus() == DocumentStatus.VALIDATED) return doc;
        if (doc.getType() == DocumentType.BON_RECEPTION || doc.getType() == DocumentType.FACTURE_ACHAT) {
            for (PurchaseDocumentLine line : doc.getLines()) {
                if (line.getProduct() == null) continue;
                Product p = productRepository.findById(line.getProduct().getId()).orElseThrow();
                BigDecimal oldQty = p.getStockQuantity() == null ? BigDecimal.ZERO : p.getStockQuantity();
                BigDecimal oldPmp = p.getPurchasePriceHt() == null ? BigDecimal.ZERO : p.getPurchasePriceHt();
                BigDecimal newQty = line.getQuantity() == null ? BigDecimal.ZERO : line.getQuantity();
                BigDecimal newPrice = line.getUnitPriceHt() == null ? BigDecimal.ZERO : line.getUnitPriceHt();
                BigDecimal denom = oldQty.add(newQty);
                if (denom.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal pmp = oldPmp.multiply(oldQty).add(newPrice.multiply(newQty)).divide(denom, 3, RoundingMode.HALF_UP);
                    p.setPurchasePriceHt(pmp);
                }
                p.setStockQuantity(oldQty.add(newQty));
                productRepository.save(p);
                movementRepository.save(StockMovement.builder()
                        .date(doc.getDate()).product(p).type("ENTREE").quantity(newQty)
                        .reason(doc.getType().name()).reference(doc.getNumber()).build());
            }
        }
        doc.setStatus(DocumentStatus.VALIDATED);
        return repo.save(doc);
    }

    @Transactional
    public void delete(Long id) { repo.deleteById(id); }
}
