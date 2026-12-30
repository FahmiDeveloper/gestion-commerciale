package com.entreprise.gestion.controller;

import com.entreprise.gestion.model.*;
import com.entreprise.gestion.service.PurchaseService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {
    private final PurchaseService service;
    public PurchaseController(PurchaseService service) { this.service = service; }

    @GetMapping public List<PurchaseDocument> list(@RequestParam(required = false) DocumentType type) { return service.list(type); }
    @GetMapping("/{id}") public PurchaseDocument get(@PathVariable Long id) { return service.get(id); }
    @PostMapping public PurchaseDocument create(@RequestBody PurchaseDocument doc) { doc.setId(null); return service.save(doc); }
    @PutMapping("/{id}") public PurchaseDocument update(@PathVariable Long id, @RequestBody PurchaseDocument doc) { doc.setId(id); return service.save(doc); }
    @PostMapping("/{id}/validate") public PurchaseDocument validate(@PathVariable Long id) { return service.validate(id); }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { service.delete(id); }
}
