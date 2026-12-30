package com.entreprise.gestion.controller;

import com.entreprise.gestion.model.Product;
import com.entreprise.gestion.model.StockMovement;
import com.entreprise.gestion.service.StockService;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final StockService stockService;
    public ProductController(StockService stockService) { this.stockService = stockService; }

    @GetMapping public List<Product> list() { return stockService.list(); }
    @GetMapping("/low-stock") public List<Product> lowStock() { return stockService.lowStock(); }
    @GetMapping("/{id}") public Product get(@PathVariable Long id) { return stockService.get(id); }
    @PostMapping public Product create(@RequestBody Product p) { p.setId(null); return stockService.save(p); }
    @PutMapping("/{id}") public Product update(@PathVariable Long id, @RequestBody Product p) { p.setId(id); return stockService.save(p); }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { stockService.delete(id); }

    @GetMapping("/movements") public List<StockMovement> movements(@RequestParam(required = false) Long productId) {
        return stockService.movements(productId);
    }

    @PostMapping("/{id}/adjust")
    public Product adjust(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        BigDecimal newQty = new BigDecimal(body.get("newQuantity").toString());
        String reason = body.get("reason") != null ? body.get("reason").toString() : "INVENTAIRE";
        return stockService.adjustStock(id, newQty, reason);
    }
}
