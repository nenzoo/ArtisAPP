package com.artisanlink.artisan.service;

import com.artisanlink.service.dto.CreateServiceRequest;
import com.artisanlink.service.dto.ServiceDTO;
import com.artisanlink.service.dto.UpdateServiceRequest;

import java.util.List;

/**
 * Service pour la gestion des services par les artisans
 */
public interface ArtisanServiceManagementService {

    /**
     * Créer un nouveau service pour l'artisan connecté
     */
    ServiceDTO createService(String firebaseUid, CreateServiceRequest request);

    /**
     * Mettre à jour un service existant
     */
    ServiceDTO updateService(String firebaseUid, Long serviceId, UpdateServiceRequest request);

    /**
     * Supprimer un service
     */
    void deleteService(String firebaseUid, Long serviceId);

    /**
     * Récupérer tous les services de l'artisan connecté
     */
    List<ServiceDTO> getMyServices(String firebaseUid);
}
