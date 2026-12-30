package com.entreprise.gestion.repository;
import com.entreprise.gestion.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
public interface PurchaseDocumentRepository extends JpaRepository<PurchaseDocument, Long> {
    List<PurchaseDocument> findByTypeOrderByDateDesc(DocumentType type);
    List<PurchaseDocument> findBySupplierIdOrderByDateDesc(Long supplierId);
    List<PurchaseDocument> findByTypeAndDateBetween(DocumentType type, LocalDate start, LocalDate end);
    @Query("select coalesce(sum(p.totalTva),0) from PurchaseDocument p where p.type='FACTURE_ACHAT' and p.status='VALIDATED' and p.date between :start and :end")
    java.math.BigDecimal sumTvaDeductibleBetween(LocalDate start, LocalDate end);
}
