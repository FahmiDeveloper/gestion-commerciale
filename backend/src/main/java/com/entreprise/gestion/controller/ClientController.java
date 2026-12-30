package com.entreprise.gestion.controller;

import com.entreprise.gestion.model.Client;
import com.entreprise.gestion.model.SalesDocument;
import com.entreprise.gestion.model.Payment;
import com.entreprise.gestion.repository.ClientRepository;
import com.entreprise.gestion.repository.SalesDocumentRepository;
import com.entreprise.gestion.repository.PaymentRepository;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/clients")
public class ClientController {
    private final ClientRepository repo;
    private final SalesDocumentRepository salesRepo;
    private final PaymentRepository paymentRepo;
    public ClientController(ClientRepository repo, SalesDocumentRepository salesRepo, PaymentRepository paymentRepo) {
        this.repo = repo; this.salesRepo = salesRepo; this.paymentRepo = paymentRepo;
    }

    @GetMapping public List<Client> list() { return repo.findAll(); }
    @GetMapping("/{id}") public Client get(@PathVariable Long id) { return repo.findById(id).orElseThrow(); }
    @PostMapping public Client create(@RequestBody Client c) { c.setId(null); return repo.save(c); }
    @PutMapping("/{id}") public Client update(@PathVariable Long id, @RequestBody Client c) { c.setId(id); return repo.save(c); }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { repo.deleteById(id); }

    @GetMapping("/{id}/fiche")
    public Map<String, Object> fiche(@PathVariable Long id) {
        Client c = repo.findById(id).orElseThrow();
        List<SalesDocument> docs = salesRepo.findByClientIdOrderByDateDesc(id);
        List<Payment> payments = paymentRepo.findByClientIdOrderByDateDesc(id);
        java.math.BigDecimal totalFactures = docs.stream()
                .filter(d -> d.getType() == com.entreprise.gestion.model.DocumentType.FACTURE && d.getStatus() == com.entreprise.gestion.model.DocumentStatus.VALIDATED)
                .map(SalesDocument::getNetToPay).filter(Objects::nonNull).reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        java.math.BigDecimal totalAvoirs = docs.stream()
                .filter(d -> d.getType() == com.entreprise.gestion.model.DocumentType.AVOIR && d.getStatus() == com.entreprise.gestion.model.DocumentStatus.VALIDATED)
                .map(SalesDocument::getNetToPay).filter(Objects::nonNull).reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        java.math.BigDecimal totalPaye = payments.stream().map(Payment::getAmount).filter(Objects::nonNull).reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("client", c);
        out.put("documents", docs);
        out.put("payments", payments);
        out.put("totalFactures", totalFactures);
        out.put("totalAvoirs", totalAvoirs);
        out.put("totalPaye", totalPaye);
        out.put("solde", totalFactures.subtract(totalAvoirs).subtract(totalPaye));
        return out;
    }
}
