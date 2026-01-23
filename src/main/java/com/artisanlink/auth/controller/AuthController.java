package com.artisanlink.auth.controller;

import com.artisanlink.auth.dto.MeResponse;
import com.artisanlink.auth.dto.UserProfileResponse;
import com.artisanlink.auth.service.AuthService;
import com.artisanlink.common.ApiResponse;
import com.google.firebase.auth.FirebaseAuthException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * POST /api/auth/me
     * Vérifie le token Firebase et crée/récupère l'utilisateur dans MySQL
     * 
     * Le token Firebase doit être envoyé dans le header Authorization: Bearer <token>
     */
    @PostMapping("/me")
    public ResponseEntity<ApiResponse<MeResponse>> verifyTokenAndCreateUser(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.fail("Token Firebase manquant ou invalide"));
            }

            String firebaseToken = authHeader.substring(7);
            MeResponse meResponse = authService.verifyFirebaseTokenAndCreateUser(firebaseToken);
            
            return ResponseEntity.ok(ApiResponse.ok("Authentification réussie", meResponse));
        } catch (FirebaseAuthException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.fail("Token Firebase invalide: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.fail("Erreur lors de l'authentification: " + e.getMessage()));
        }
    }

    /**
     * GET /api/auth/profile
     * Retourne les informations de l'utilisateur actuellement authentifié
     * 
     * L'utilisateur doit être authentifié via FirebaseTokenFilter
     */
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile() {
        try {
            UserProfileResponse profile = authService.getCurrentUserProfile();
            return ResponseEntity.ok(ApiResponse.ok("Profil récupéré avec succès", profile));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.fail("Erreur lors de la récupération du profil: " + e.getMessage()));
        }
    }
}
