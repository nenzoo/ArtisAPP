package com.artisanlink.artisan.controller;

import com.artisanlink.artisan.dto.ArtisanProfileDTO;
import com.artisanlink.artisan.dto.CreateArtisanProfileRequest;
import com.artisanlink.artisan.dto.UpdateArtisanProfileRequest;
import com.artisanlink.artisan.service.ArtisanService;
import com.artisanlink.common.ApiResponse;
import com.artisanlink.user.model.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Contrôleur REST pour la gestion des profils artisans
 * 
 * Endpoints publics (GET uniquement) - Pas d'authentification requise:
 * - GET /artisans/{id} - Consultation du profil d'un artisan avec ses services
 * 
 * Endpoints protégés (Sprint 3) - Authentification Firebase requise:
 * - POST /artisan/profile - Création d'un profil artisan
 * - PUT /artisan/profile - Modification d'un profil artisan
 * - GET /artisan/profile/me - Récupération de mon profil artisan
 */
@RestController
@RequiredArgsConstructor
public class ArtisanController {

    private final ArtisanService artisanService;

    /**
     * Récupère le profil complet d'un artisan avec tous ses services
     * Endpoint public (Sprint 2)
     * 
     * @param id ID de l'artisan
     * @return Profil de l'artisan avec la liste de ses services
     */
    @GetMapping("/artisans/{id}")
    public ResponseEntity<ArtisanProfileDTO> getArtisanProfile(@PathVariable Long id) {
        return ResponseEntity.ok(artisanService.getArtisanProfile(id));
    }

    /**
     * Créer un profil artisan pour l'utilisateur connecté
     * Endpoint protégé - Authentification requise
     * 
     * @param request        Données du profil artisan
     * @param authentication Authentification Spring Security
     * @return Profil artisan créé
     */
    @PostMapping("/artisan/profile")
    public ResponseEntity<ApiResponse<ArtisanProfileDTO>> createArtisanProfile(
            @Valid @RequestBody CreateArtisanProfileRequest request,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        ArtisanProfileDTO profile = artisanService.createArtisanProfile(user.getFirebaseUid(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Profil artisan créé avec succès", profile));
    }

    /**
     * Mettre à jour le profil artisan de l'utilisateur connecté
     * Endpoint protégé - Authentification requise
     * 
     * @param request        Données à mettre à jour
     * @param authentication Authentification Spring Security
     * @return Profil artisan mis à jour
     */
    @PutMapping("/artisan/profile")
    public ResponseEntity<ApiResponse<ArtisanProfileDTO>> updateArtisanProfile(
            @Valid @RequestBody UpdateArtisanProfileRequest request,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        ArtisanProfileDTO profile = artisanService.updateArtisanProfile(user.getFirebaseUid(), request);
        return ResponseEntity.ok(ApiResponse.ok("Profil artisan mis à jour avec succès", profile));
    }

    /**
     * Récupérer mon profil artisan
     * Endpoint protégé - Authentification requise
     * 
     * @param authentication Authentification Spring Security
     * @return Mon profil artisan
     */
    @GetMapping("/artisan/profile/me")
    public ResponseEntity<ApiResponse<ArtisanProfileDTO>> getMyArtisanProfile(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        ArtisanProfileDTO profile = artisanService.getMyArtisanProfile(user.getFirebaseUid());
        return ResponseEntity.ok(ApiResponse.ok("Profil artisan récupéré avec succès", profile));
    }
}
