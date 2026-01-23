package com.artisanlink.auth.controller;

import com.artisanlink.auth.dto.AuthResponse;
import com.artisanlink.auth.dto.GoogleRegisterRequest;
import com.artisanlink.auth.dto.LoginRequest;
import com.artisanlink.auth.dto.MeResponse;
import com.artisanlink.auth.dto.RegisterRequest;
import com.artisanlink.auth.dto.UserProfileResponse;
import com.artisanlink.auth.service.AuthService;
import com.artisanlink.common.ApiResponse;
import com.google.firebase.auth.FirebaseAuthException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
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
     * POST /api/auth/register
     * Enregistre un nouvel utilisateur avec email/password
     * 
     * Le frontend doit d'abord créer le compte Firebase avec createUserWithEmailAndPassword,
     * puis appeler cet endpoint avec le token Firebase obtenu.
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest) {
        try {
            // Récupérer le token Firebase depuis le header Authorization
            String authHeader = httpRequest.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.fail("Token Firebase manquant. Format attendu: Authorization: Bearer <token>"));
            }

            String firebaseToken = authHeader.substring(7).trim();
            
            if (firebaseToken.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.fail("Token Firebase vide"));
            }

            AuthResponse authResponse = authService.register(request, firebaseToken);
            return ResponseEntity.ok(ApiResponse.ok("Inscription réussie", authResponse));
        } catch (FirebaseAuthException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.fail("Token Firebase invalide: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.fail("Erreur lors de l'inscription: " + e.getMessage()));
        }
    }

    /**
     * POST /api/auth/login
     * Connecte un utilisateur avec email/password
     * 
     * Le frontend doit d'abord se connecter à Firebase avec signInWithEmailAndPassword,
     * puis appeler cet endpoint avec le token Firebase obtenu.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        try {
            // Récupérer le token Firebase depuis le header Authorization
            String authHeader = httpRequest.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.fail("Token Firebase manquant. Format attendu: Authorization: Bearer <token>"));
            }

            String firebaseToken = authHeader.substring(7).trim();
            
            if (firebaseToken.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.fail("Token Firebase vide"));
            }

            AuthResponse authResponse = authService.login(request, firebaseToken);
            return ResponseEntity.ok(ApiResponse.ok("Connexion réussie", authResponse));
        } catch (FirebaseAuthException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.fail("Token Firebase invalide: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.fail("Erreur lors de la connexion: " + e.getMessage()));
        }
    }

    /**
     * POST /api/auth/google
     * Enregistre ou connecte un utilisateur avec Google
     * 
     * Le frontend doit d'abord se connecter avec Google via Firebase,
     * puis appeler cet endpoint avec le token Firebase et les informations utilisateur.
     */
    @PostMapping("/google")
    public ResponseEntity<ApiResponse<AuthResponse>> registerWithGoogle(
            @Valid @RequestBody GoogleRegisterRequest request) {
        try {
            AuthResponse authResponse = authService.registerWithGoogle(request);
            return ResponseEntity.ok(ApiResponse.ok("Authentification Google réussie", authResponse));
        } catch (FirebaseAuthException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.fail("Token Firebase invalide: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.fail("Erreur lors de l'authentification Google: " + e.getMessage()));
        }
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
                        .body(ApiResponse.fail("Token Firebase manquant. Format attendu: Authorization: Bearer <token>"));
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
                        .body(ApiResponse.fail("Format de token invalide. Un Firebase ID Token doit être un JWT avec 3 parties séparées par des points."));
            }
            
            MeResponse meResponse = authService.verifyFirebaseTokenAndCreateUser(firebaseToken);
            
            return ResponseEntity.ok(ApiResponse.ok("Authentification réussie", meResponse));
        } catch (FirebaseAuthException e) {
            String errorMessage = e.getMessage();
            if (errorMessage.contains("Failed to parse")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.fail("Token Firebase invalide. Assurez-vous d'utiliser un Firebase ID Token (pas un custom token). " +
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
