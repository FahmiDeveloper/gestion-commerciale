package com.entreprise.gestion.service;

import com.entreprise.gestion.model.*;
import com.entreprise.gestion.repository.ProductRepository;
import com.entreprise.gestion.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class StockService {
    private final ProductRepository productRepository;
    private final StockMovementRepository movementRepository;

    public StockService(ProductRepository productRepository, StockMovementRepository movementRepository) {
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
    }

    public List<Product> list() { return productRepository.findAll(); }
    public Product get(Long id) { return productRepository.findById(id).orElseThrow(() -> new RuntimeException("Article introuvable")); }
    public Product save(Product p) { return productRepository.save(p); }
    public void delete(Long id) { productRepository.deleteById(id); }
    public List<Product> lowStock() {
        return productRepository.findByActiveTrue().stream()
                .filter(p -> p.getStockQuantity() != null && p.getMinStock() != null
                        && p.getStockQuantity().compareTo(p.getMinStock()) <= 0)
                .toList();
    }
    public List<StockMovement> movements(Long productId) {
        return productId == null ? movementRepository.findAllByOrderByDateDescIdDesc()
                : movementRepository.findByProductIdOrderByDateDescIdDesc(productId);
    }

    @Transactional
    public void applyMovement(Long productId, BigDecimal qty, String type, String reason, String reference, LocalDate date) {
        Product p = get(productId);
        BigDecimal q = qty == null ? BigDecimal.ZERO : qty;
        if ("ENTREE".equals(type)) {
            p.setStockQuantity(p.getStockQuantity().add(q));
        } else {
            p.setStockQuantity(p.getStockQuantity().subtract(q));
        }
        productRepository.save(p);
        movementRepository.save(StockMovement.builder()
                .date(date != null ? date : LocalDate.now())
                .product(p)
                .type(type)
                .quantity(q)
                .reason(reason)
                .reference(reference)
                .build());
    }

    @Transactional
    public Product adjustStock(Long productId, BigDecimal newQuantity, String reason) {
        Product p = get(productId);
        BigDecimal diff = newQuantity.subtract(p.getStockQuantity());
        String type = diff.compareTo(BigDecimal.ZERO) >= 0 ? "ENTREE" : "SORTIE";
        applyMovement(productId, diff.abs(), type, reason == null ? "INVENTAIRE" : reason, "AJUST-" + productId, LocalDate.now());
        return get(productId);
    }
}
