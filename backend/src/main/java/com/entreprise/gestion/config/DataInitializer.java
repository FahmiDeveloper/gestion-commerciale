package com.entreprise.gestion.config;

import com.entreprise.gestion.model.Role;
import com.entreprise.gestion.model.User;
import com.entreprise.gestion.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initData(UserRepository userRepository, PasswordEncoder encoder) {
        return args -> {
            if (!userRepository.existsByUsername("admin")) {
                userRepository.save(User.builder()
                        .username("admin")
                        .password(encoder.encode("admin123"))
                        .fullName("Administrateur")
                        .role(Role.ADMIN)
                        .active(true)
                        .build());
            }
        };
    }
}
