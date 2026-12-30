package com.entreprise.gestion.repository;
import com.entreprise.gestion.model.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findByProductIdOrderByDateDescIdDesc(Long productId);
    List<StockMovement> findAllByOrderByDateDescIdDesc();
}
