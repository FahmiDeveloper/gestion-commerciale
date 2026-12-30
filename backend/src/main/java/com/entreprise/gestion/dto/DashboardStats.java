package com.entreprise.gestion.dto;
import lombok.*;
import java.math.BigDecimal;
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder
public class DashboardStats {
    private BigDecimal caJour;
    private BigDecimal caMois;
    private BigDecimal caAnnee;
    private BigDecimal ventesMoisHt;
    private BigDecimal achatsMoisHt;
    private BigDecimal margeBruteMois;
    private BigDecimal creancesClients;
    private BigDecimal dettesFournisseurs;
    private long lowStockCount;
    private long facturesCountMois;
}
