package com.entreprise.gestion.dto;
import lombok.*;
@Getter @Setter @AllArgsConstructor @NoArgsConstructor @Builder
public class AuthResponse {
    private String token;
    private String username;
    private String fullName;
    private String role;
}
