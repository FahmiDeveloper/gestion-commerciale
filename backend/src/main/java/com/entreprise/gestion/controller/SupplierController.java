package com.entreprise.gestion.controller;

import com.entreprise.gestion.model.Supplier;
import com.entreprise.gestion.repository.SupplierRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {
    private final SupplierRepository repo;
    public SupplierController(SupplierRepository repo) { this.repo = repo; }

    @GetMapping public List<Supplier> list() { return repo.findAll(); }
    @GetMapping("/{id}") public Supplier get(@PathVariable Long id) { return repo.findById(id).orElseThrow(); }
    @PostMapping public Supplier create(@RequestBody Supplier s) { s.setId(null); return repo.save(s); }
    @PutMapping("/{id}") public Supplier update(@PathVariable Long id, @RequestBody Supplier s) { s.setId(id); return repo.save(s); }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { repo.deleteById(id); }
}
