package com.artisanlink.artisan.controller;

import com.artisanlink.artisan.dto.ArtisanProfileDTO;
import com.artisanlink.artisan.service.ArtisanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur REST pour la gestion des profils artisans
 * 
 * Endpoints publics (GET uniquement) - Pas d'authentification requise:
 * - GET /artisans/{id} - Consultation du profil d'un artisan avec ses services
 * 
 * Endpoints protégés (futur Sprint 3) - Authentification Firebase requise:
 * - POST /artisans - Création d'un profil artisan
 * - PUT /artisans/{id} - Modification d'un profil artisan
 * - DELETE /artisans/{id} - Suppression d'un profil artisan
 */
@RestController
@RequestMapping("/artisans")
@RequiredArgsConstructor
public class ArtisanController {

    private final ArtisanService artisanService;

    /**
     * Récupère le profil complet d'un artisan avec tous ses services
     * 
     * @param id ID de l'artisan
     * @return Profil de l'artisan avec la liste de ses services
     */
    @GetMapping("/{id}")
    public ResponseEntity<ArtisanProfileDTO> getArtisanProfile(@PathVariable Long id) {
        return ResponseEntity.ok(artisanService.getArtisanProfile(id));
    }
}
