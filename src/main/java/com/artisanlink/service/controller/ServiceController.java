package com.artisanlink.service.controller;

import com.artisanlink.service.dto.ServiceDTO;
import com.artisanlink.service.service.ServiceListingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST pour la gestion des services
 * 
 * Endpoints publics (GET uniquement) - Pas d'authentification requise:
 * - GET /services - Liste de tous les services
 * - GET /services/search - Recherche de services
 * - GET /services/{id} - Détails d'un service
 * 
 * Endpoints protégés (futur Sprint 3) - Authentification Firebase requise:
 * - POST /services - Création d'un service
 * - PUT /services/{id} - Modification d'un service
 * - DELETE /services/{id} - Suppression d'un service
 */
@RestController
@RequestMapping("/services")
@RequiredArgsConstructor
public class ServiceController {

    private final ServiceListingService serviceListingService;

    /**
     * Récupère tous les services disponibles
     * 
     * @return Liste de tous les services
     */
    @GetMapping
    public ResponseEntity<List<ServiceDTO>> getAllServices() {
        List<ServiceDTO> services = serviceListingService.getAllServices();
        return ResponseEntity.ok(services);
    }

    /**
     * Recherche des services par catégorie et/ou ville
     * 
     * @param category Catégorie du service (optionnel)
     * @param city     Ville du service (optionnel)
     * @return Liste des services filtrés
     */
    @GetMapping("/search")
    public ResponseEntity<List<ServiceDTO>> searchServices(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String city) {
        return ResponseEntity.ok(serviceListingService.searchServices(category, city));
    }

    /**
     * Récupère un service par son ID
     * 
     * @param id ID du service
     * @return Détails du service
     */
    @GetMapping("/{id}")
    public ResponseEntity<ServiceDTO> getServiceById(@PathVariable Long id) {
        return ResponseEntity.ok(serviceListingService.getServiceById(id));
    }
}
