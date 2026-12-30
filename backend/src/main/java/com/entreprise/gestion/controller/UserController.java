package com.entreprise.gestion.controller;

import com.entreprise.gestion.model.Role;
import com.entreprise.gestion.model.User;
import com.entreprise.gestion.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    public UserController(UserRepository repo, PasswordEncoder encoder) { this.repo = repo; this.encoder = encoder; }

    @GetMapping public List<User> list() {
        List<User> all = repo.findAll();
        all.forEach(u -> u.setPassword(null));
        return all;
    }

    @PostMapping public User create(@RequestBody Map<String, String> body) {
        User u = User.builder()
                .username(body.get("username"))
                .password(encoder.encode(body.get("password")))
                .fullName(body.get("fullName"))
                .role(Role.valueOf(body.get("role")))
                .active(true)
                .build();
        User saved = repo.save(u);
        saved.setPassword(null);
        return saved;
    }

    @PutMapping("/{id}")
    public User update(@PathVariable Long id, @RequestBody Map<String, String> body) {
        User u = repo.findById(id).orElseThrow();
        if (body.get("fullName") != null) u.setFullName(body.get("fullName"));
        if (body.get("role") != null) u.setRole(Role.valueOf(body.get("role")));
        if (body.get("active") != null) u.setActive(Boolean.parseBoolean(body.get("active")));
        if (body.get("password") != null && !body.get("password").isBlank()) u.setPassword(encoder.encode(body.get("password")));
        User saved = repo.save(u);
        saved.setPassword(null);
        return saved;
    }

    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { repo.deleteById(id); }
}
