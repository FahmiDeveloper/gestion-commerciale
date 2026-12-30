package com.entreprise.gestion.service;

import com.entreprise.gestion.model.Payment;
import com.entreprise.gestion.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class PaymentService {
    private final PaymentRepository repo;
    public PaymentService(PaymentRepository repo) { this.repo = repo; }

    public List<Payment> list() { return repo.findAll(); }
    public List<Payment> byClient(Long clientId) { return repo.findByClientIdOrderByDateDesc(clientId); }
    public List<Payment> bySupplier(Long supplierId) { return repo.findBySupplierIdOrderByDateDesc(supplierId); }
    public List<Payment> byDate(LocalDate start, LocalDate end) { return repo.findByDateBetweenOrderByDateDesc(start, end); }
    public Payment get(Long id) { return repo.findById(id).orElseThrow(() -> new RuntimeException("Paiement introuvable")); }
    public Payment save(Payment p) { if (p.getDate() == null) p.setDate(LocalDate.now()); return repo.save(p); }
    public void delete(Long id) { repo.deleteById(id); }
}
