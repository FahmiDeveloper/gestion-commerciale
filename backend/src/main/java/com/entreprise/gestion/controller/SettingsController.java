package com.entreprise.gestion.controller;

import com.entreprise.gestion.model.CompanySettings;
import com.entreprise.gestion.repository.CompanySettingsRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {
    private final CompanySettingsRepository repo;
    public SettingsController(CompanySettingsRepository repo) { this.repo = repo; }

    @GetMapping
    public CompanySettings get() {
        return repo.findAll().stream().findFirst().orElseGet(() -> repo.save(CompanySettings.builder().name("Mon Entreprise").build()));
    }

    @GetMapping("/public")
    public CompanySettings getPublic() { return get(); }

    @PutMapping
    public CompanySettings update(@RequestBody CompanySettings s) {
        CompanySettings existing = get();
        s.setId(existing.getId());
        return repo.save(s);
    }
}
