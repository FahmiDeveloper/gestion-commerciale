package com.entreprise.gestion.controller;

import com.entreprise.gestion.model.*;
import com.entreprise.gestion.service.SalesService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/sales")
public class SalesController {
    private final SalesService service;
    public SalesController(SalesService service) { this.service = service; }

    @GetMapping
    public List<SalesDocument> list(@RequestParam(required = false) DocumentType type) { return service.list(type); }

    @GetMapping("/{id}") public SalesDocument get(@PathVariable Long id) { return service.get(id); }

    @PostMapping public SalesDocument create(@RequestBody SalesDocument doc) { doc.setId(null); return service.save(doc); }

    @PutMapping("/{id}") public SalesDocument update(@PathVariable Long id, @RequestBody SalesDocument doc) { doc.setId(id); return service.save(doc); }

    @PostMapping("/{id}/validate") public SalesDocument validate(@PathVariable Long id) { return service.validate(id); }

    @PostMapping("/{id}/convert")
    public SalesDocument convert(@PathVariable Long id, @RequestParam DocumentType targetType) { return service.convert(id, targetType); }

    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { service.delete(id); }
}
