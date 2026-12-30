package com.entreprise.gestion.repository;
import com.entreprise.gestion.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
public interface SalesDocumentRepository extends JpaRepository<SalesDocument, Long> {
    List<SalesDocument> findByTypeOrderByDateDesc(DocumentType type);
    List<SalesDocument> findByClientIdOrderByDateDesc(Long clientId);
    List<SalesDocument> findByTypeAndDateBetween(DocumentType type, LocalDate start, LocalDate end);
    long countByType(DocumentType type);
    @Query("select coalesce(sum(s.totalTtc),0) from SalesDocument s where s.type='FACTURE' and s.status='VALIDATED' and s.date between :start and :end")
    java.math.BigDecimal sumFactureTtcBetween(LocalDate start, LocalDate end);
    @Query("select coalesce(sum(s.totalHt),0) from SalesDocument s where s.type='FACTURE' and s.status='VALIDATED' and s.date between :start and :end")
    java.math.BigDecimal sumFactureHtBetween(LocalDate start, LocalDate end);
}
