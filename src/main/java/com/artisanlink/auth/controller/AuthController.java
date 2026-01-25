package com.artisanlink.auth.controller;

import com.artisanlink.auth.dto.UserSyncRequest;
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
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * POST /api/auth/me
     * Vérifie le token Firebase et crée/récupère l'utilisateur dans MySQL.
     * C'est le point d'entrée unique pour le login et le register.
     * 
     * ⚠️ IMPORTANT: Cet endpoint est PUBLIC (pas d'authentification requise)
     * car c'est l'endpoint d'authentification initiale. Le token Firebase
     * est vérifié dans le contrôleur lui-même, pas par le filtre de sécurité.
     * 
     * Le token Firebase doit être envoyé dans le header Authorization: Bearer <token>
     */
    @PostMapping("/me")
    public ResponseEntity<ApiResponse<MeResponse>> verifyTokenAndCreateUser(
            HttpServletRequest request,
            @RequestBody(required = false) UserSyncRequest syncRequest) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse
                                .fail("Token Firebase manquant. Format attendu: Authorization: Bearer <token>"));
            }

            String firebaseToken = authHeader.substring(7).trim();

            // Validation basique du format JWT
            if (firebaseToken.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.fail("Token Firebase vide"));
            }

            // Un JWT Firebase ID Token doit avoir 3 parties séparées par des points
            String[] parts = firebaseToken.split("\\.");
            if (parts.length != 3) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.fail(
                                "Format de token invalide. Un Firebase ID Token doit être un JWT avec 3 parties séparées par des points."));
            }

            MeResponse meResponse = authService.verifyFirebaseTokenAndCreateUser(firebaseToken, syncRequest);

            return ResponseEntity.ok(ApiResponse.ok("Authentification réussie", meResponse));
        } catch (FirebaseAuthException e) {
            String errorMessage = e.getMessage();
            if (errorMessage.contains("Failed to parse")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.fail(
                                "Token Firebase invalide. Assurez-vous d'utiliser un Firebase ID Token (pas un custom token). "
                                        +
                                        "Obtenez-le depuis votre application Flutter/Angular après authentification Firebase."));
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.fail("Token Firebase invalide: " + errorMessage));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.fail("Erreur lors de l'authentification: " + e.getMessage()));
        }
    }

    /**
     * GET /api/auth/profile
     * Retourne les informations de l'utilisateur actuellement authentifié
     * 
     * ⚠️ PROTÉGÉ: L'utilisateur doit être authentifié via FirebaseTokenFilter.
     * Un token Firebase valide est requis dans le header Authorization.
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
