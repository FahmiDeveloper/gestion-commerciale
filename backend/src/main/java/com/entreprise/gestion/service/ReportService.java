package com.entreprise.gestion.service;

import com.entreprise.gestion.dto.DashboardStats;
import com.entreprise.gestion.model.*;
import com.entreprise.gestion.repository.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {
    private final SalesDocumentRepository salesRepo;
    private final PurchaseDocumentRepository purchaseRepo;
    private final PaymentRepository paymentRepo;
    private final ProductRepository productRepository;

    public ReportService(SalesDocumentRepository salesRepo, PurchaseDocumentRepository purchaseRepo,
                         PaymentRepository paymentRepo, ProductRepository productRepository) {
        this.salesRepo = salesRepo;
        this.purchaseRepo = purchaseRepo;
        this.paymentRepo = paymentRepo;
        this.productRepository = productRepository;
    }

    public DashboardStats dashboard() {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate yearStart = today.withDayOfYear(1);

        BigDecimal caJour = salesRepo.sumFactureTtcBetween(today, today);
        BigDecimal caMois = salesRepo.sumFactureTtcBetween(monthStart, today);
        BigDecimal caAnnee = salesRepo.sumFactureTtcBetween(yearStart, today);
        BigDecimal ventesMoisHt = salesRepo.sumFactureHtBetween(monthStart, today);

        // achats mois
        BigDecimal achatsMoisHt = purchaseRepo.findByTypeAndDateBetween(DocumentType.FACTURE_ACHAT, monthStart, today)
                .stream().filter(d -> d.getStatus() == DocumentStatus.VALIDATED)
                .map(PurchaseDocument::getTotalHt).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal creances = salesRepo.findByTypeOrderByDateDesc(DocumentType.FACTURE).stream()
                .filter(d -> d.getStatus() == DocumentStatus.VALIDATED)
                .map(SalesDocument::getNetToPay).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add)
                .subtract(paymentRepo.findAll().stream().filter(p -> "CLIENT".equals(p.getPartyType()))
                        .map(Payment::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add));

        BigDecimal dettes = purchaseRepo.findByTypeOrderByDateDesc(DocumentType.FACTURE_ACHAT).stream()
                .filter(d -> d.getStatus() == DocumentStatus.VALIDATED)
                .map(PurchaseDocument::getNetToPay).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add)
                .subtract(paymentRepo.findAll().stream().filter(p -> "SUPPLIER".equals(p.getPartyType()))
                        .map(Payment::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add));

        long lowStock = productRepository.findByActiveTrue().stream()
                .filter(p -> p.getStockQuantity() != null && p.getMinStock() != null && p.getStockQuantity().compareTo(p.getMinStock()) <= 0)
                .count();

        long facturesCountMois = salesRepo.findByTypeAndDateBetween(DocumentType.FACTURE, monthStart, today).size();

        return DashboardStats.builder()
                .caJour(nz(caJour)).caMois(nz(caMois)).caAnnee(nz(caAnnee))
                .ventesMoisHt(nz(ventesMoisHt)).achatsMoisHt(nz(achatsMoisHt))
                .margeBruteMois(nz(ventesMoisHt).subtract(nz(achatsMoisHt)))
                .creancesClients(creances.max(BigDecimal.ZERO))
                .dettesFournisseurs(dettes.max(BigDecimal.ZERO))
                .lowStockCount(lowStock)
                .facturesCountMois(facturesCountMois)
                .build();
    }

    public Map<String, Object> tvaReport(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        List<SalesDocument> ventes = salesRepo.findByTypeAndDateBetween(DocumentType.FACTURE, start, end)
                .stream().filter(d -> d.getStatus() == DocumentStatus.VALIDATED).toList();
        List<SalesDocument> avoirs = salesRepo.findByTypeAndDateBetween(DocumentType.AVOIR, start, end)
                .stream().filter(d -> d.getStatus() == DocumentStatus.VALIDATED).toList();
        List<PurchaseDocument> achats = purchaseRepo.findByTypeAndDateBetween(DocumentType.FACTURE_ACHAT, start, end)
                .stream().filter(d -> d.getStatus() == DocumentStatus.VALIDATED).toList();

        BigDecimal tvaCollectee = ventes.stream().map(SalesDocument::getTotalTva).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add)
                .subtract(avoirs.stream().map(SalesDocument::getTotalTva).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add));
        BigDecimal tvaDeductible = achats.stream().map(PurchaseDocument::getTotalTva).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tvaAPayer = tvaCollectee.subtract(tvaDeductible);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("periode", ym.toString());
        out.put("tvaCollectee", tvaCollectee);
        out.put("tvaDeductible", tvaDeductible);
        out.put("tvaAPayer", tvaAPayer);
        out.put("creditTva", tvaAPayer.compareTo(BigDecimal.ZERO) < 0 ? tvaAPayer.abs() : BigDecimal.ZERO);
        out.put("ventes", ventes);
        out.put("avoirs", avoirs);
        out.put("achats", achats);
        return out;
    }

    public List<Map<String, Object>> salesJournal(LocalDate start, LocalDate end) {
        List<SalesDocument> docs = salesRepo.findByTypeAndDateBetween(DocumentType.FACTURE, start, end);
        docs.addAll(salesRepo.findByTypeAndDateBetween(DocumentType.AVOIR, start, end));
        docs.sort(Comparator.comparing(SalesDocument::getDate).thenComparing(SalesDocument::getId));
        return docs.stream().map(d -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("date", d.getDate());
            m.put("numero", d.getNumber());
            m.put("type", d.getType().name());
            m.put("client", d.getClient() != null ? d.getClient().getName() : "");
            m.put("matriculeFiscal", d.getClient() != null ? d.getClient().getMatriculeFiscal() : "");
            m.put("totalHt", d.getTotalHt());
            m.put("totalTva", d.getTotalTva());
            m.put("timbre", d.getTimbreFiscal());
            m.put("totalTtc", d.getTotalTtc());
            return m;
        }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> purchaseJournal(LocalDate start, LocalDate end) {
        List<PurchaseDocument> docs = purchaseRepo.findByTypeAndDateBetween(DocumentType.FACTURE_ACHAT, start, end);
        docs.sort(Comparator.comparing(PurchaseDocument::getDate).thenComparing(PurchaseDocument::getId));
        return docs.stream().map(d -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("date", d.getDate());
            m.put("numero", d.getNumber());
            m.put("fournisseur", d.getSupplier() != null ? d.getSupplier().getName() : "");
            m.put("matriculeFiscal", d.getSupplier() != null ? d.getSupplier().getMatriculeFiscal() : "");
            m.put("totalHt", d.getTotalHt());
            m.put("totalTva", d.getTotalTva());
            m.put("timbre", d.getTimbreFiscal());
            m.put("totalTtc", d.getTotalTtc());
            return m;
        }).collect(Collectors.toList());
    }

    public Map<String, Object> recetteJournaliere(LocalDate date) {
        List<SalesDocument> factures = salesRepo.findByTypeAndDateBetween(DocumentType.FACTURE, date, date);
        List<Payment> payments = paymentRepo.findByDateBetweenOrderByDateDesc(date, date)
                .stream().filter(p -> "CLIENT".equals(p.getPartyType())).toList();
        BigDecimal totalVentes = factures.stream().map(SalesDocument::getTotalTtc).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, BigDecimal> byMode = new LinkedHashMap<>();
        for (PaymentMethod m : PaymentMethod.values()) byMode.put(m.name(), BigDecimal.ZERO);
        for (Payment p : payments) {
            String k = p.getMethod() != null ? p.getMethod().name() : "ESPECES";
            byMode.put(k, byMode.getOrDefault(k, BigDecimal.ZERO).add(nz(p.getAmount())));
        }
        BigDecimal totalEncaisse = payments.stream().map(Payment::getAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("date", date);
        out.put("totalVentes", totalVentes);
        out.put("totalEncaisse", totalEncaisse);
        out.put("byMode", byMode);
        out.put("factures", factures);
        out.put("payments", payments);
        return out;
    }

    private BigDecimal nz(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }
}
