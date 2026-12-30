package com.entreprise.gestion.repository;
import com.entreprise.gestion.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByActiveTrue();
    List<Product> findByActiveTrueAndStockQuantityLessThanEqual(java.math.BigDecimal min);
}
