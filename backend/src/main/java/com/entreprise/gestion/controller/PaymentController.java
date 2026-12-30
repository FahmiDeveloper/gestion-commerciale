package com.entreprise.gestion.controller;

import com.entreprise.gestion.model.Payment;
import com.entreprise.gestion.service.PaymentService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService service;
    public PaymentController(PaymentService service) { this.service = service; }

    @GetMapping public List<Payment> list() { return service.list(); }
    @GetMapping("/by-client/{id}") public List<Payment> byClient(@PathVariable Long id) { return service.byClient(id); }
    @GetMapping("/by-supplier/{id}") public List<Payment> bySupplier(@PathVariable Long id) { return service.bySupplier(id); }
    @GetMapping("/by-date")
    public List<Payment> byDate(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return service.byDate(start, end);
    }
    @GetMapping("/{id}") public Payment get(@PathVariable Long id) { return service.get(id); }
    @PostMapping public Payment create(@RequestBody Payment p) { p.setId(null); return service.save(p); }
    @PutMapping("/{id}") public Payment update(@PathVariable Long id, @RequestBody Payment p) { p.setId(id); return service.save(p); }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { service.delete(id); }
}
