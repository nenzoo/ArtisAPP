package com.artisanlink.artisan.controller;

import com.artisanlink.artisan.service.ArtisanServiceManagementService;
import com.artisanlink.common.ApiResponse;
import com.artisanlink.service.dto.CreateServiceRequest;
import com.artisanlink.service.dto.ServiceDTO;
import com.artisanlink.service.dto.UpdateServiceRequest;
import com.artisanlink.user.model.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST pour la gestion des services par les artisans
 * 
 * Tous les endpoints nécessitent une authentification Firebase
 * et un profil artisan existant
 */
@RestController
@RequestMapping("/artisan/services")
@RequiredArgsConstructor
public class ArtisanServiceController {

    private final ArtisanServiceManagementService serviceManagementService;

    /**
     * Créer un nouveau service
     * 
     * @param request        Données du service
     * @param authentication Authentification Spring Security
     * @return Service créé
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ServiceDTO>> createService(
            @Valid @RequestBody CreateServiceRequest request,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        ServiceDTO service = serviceManagementService.createService(user.getFirebaseUid(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Service créé avec succès", service));
    }

    /**
     * Mettre à jour un service existant
     * 
     * @param id             ID du service
     * @param request        Données à mettre à jour
     * @param authentication Authentification Spring Security
     * @return Service mis à jour
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ServiceDTO>> updateService(
            @PathVariable Long id,
            @Valid @RequestBody UpdateServiceRequest request,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        ServiceDTO service = serviceManagementService.updateService(user.getFirebaseUid(), id, request);
        return ResponseEntity.ok(ApiResponse.ok("Service mis à jour avec succès", service));
    }

    /**
     * Supprimer un service
     * 
     * @param id             ID du service
     * @param authentication Authentification Spring Security
     * @return Confirmation de suppression
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteService(
            @PathVariable Long id,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        serviceManagementService.deleteService(user.getFirebaseUid(), id);
        return ResponseEntity.ok(ApiResponse.ok("Service supprimé avec succès", null));
    }

    /**
     * Récupérer tous mes services
     * 
     * @param authentication Authentification Spring Security
     * @return Liste de mes services
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<ServiceDTO>>> getMyServices(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        List<ServiceDTO> services = serviceManagementService.getMyServices(user.getFirebaseUid());
        return ResponseEntity.ok(ApiResponse.ok("Services récupérés avec succès", services));
    }
}
