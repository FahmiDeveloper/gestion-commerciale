package com.entreprise.gestion.repository;
import com.entreprise.gestion.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByClientIdOrderByDateDesc(Long clientId);
    List<Payment> findBySupplierIdOrderByDateDesc(Long supplierId);
    List<Payment> findByDateBetweenOrderByDateDesc(LocalDate start, LocalDate end);
    @Query("select coalesce(sum(p.amount),0) from Payment p where p.partyType='CLIENT' and p.date between :start and :end")
    java.math.BigDecimal sumClientPaymentsBetween(LocalDate start, LocalDate end);
    @Query("select coalesce(sum(p.amount),0) from Payment p where p.partyType='SUPPLIER' and p.date between :start and :end")
    java.math.BigDecimal sumSupplierPaymentsBetween(LocalDate start, LocalDate end);
}
