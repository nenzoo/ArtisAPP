package com.artisanlink.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private UserProfileResponse user;
    private String message;
    private String firebaseToken; // Token Firebase pour les requêtes suivantes
}
