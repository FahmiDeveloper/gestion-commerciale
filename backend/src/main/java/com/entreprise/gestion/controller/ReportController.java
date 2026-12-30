package com.entreprise.gestion.controller;

import com.entreprise.gestion.dto.DashboardStats;
import com.entreprise.gestion.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService service;
    public ReportController(ReportService service) { this.service = service; }

    @GetMapping("/dashboard") public DashboardStats dashboard() { return service.dashboard(); }

    @GetMapping("/tva")
    public Map<String, Object> tva(@RequestParam int year, @RequestParam int month) { return service.tvaReport(year, month); }

    @GetMapping("/journal-ventes")
    public List<Map<String, Object>> journalVentes(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return service.salesJournal(start, end);
    }

    @GetMapping("/journal-achats")
    public List<Map<String, Object>> journalAchats(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return service.purchaseJournal(start, end);
    }

    @GetMapping("/recette-journaliere")
    public Map<String, Object> recette(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.recetteJournaliere(date);
    }
}
