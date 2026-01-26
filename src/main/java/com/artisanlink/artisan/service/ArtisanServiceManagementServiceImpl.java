package com.artisanlink.artisan.service;

import com.artisanlink.artisan.dto.ArtisanSummaryDTO;
import com.artisanlink.artisan.model.ArtisanProfile;
import com.artisanlink.artisan.repository.ArtisanRepository;
import com.artisanlink.exception.ResourceNotFoundException;
import com.artisanlink.service.dto.CreateServiceRequest;
import com.artisanlink.service.dto.ServiceDTO;
import com.artisanlink.service.dto.UpdateServiceRequest;
import com.artisanlink.service.model.Service;
import com.artisanlink.service.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class ArtisanServiceManagementServiceImpl implements ArtisanServiceManagementService {

    private final ArtisanRepository artisanRepository;
    private final ServiceRepository serviceRepository;

    @Override
    @Transactional
    public ServiceDTO createService(String firebaseUid, CreateServiceRequest request) {
        // Récupérer le profil artisan de l'utilisateur
        ArtisanProfile artisanProfile = artisanRepository.findByUserFirebaseUid(firebaseUid)
                .orElseThrow(
                        () -> new RuntimeException("Vous devez créer un profil artisan avant de créer un service"));

        // Créer le service
        Service service = Service.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .city(request.getCity())
                .priceType(request.getPriceType())
                .priceValue(request.getPriceValue())
                .active(true)
                .artisan(artisanProfile)
                .build();

        service = serviceRepository.save(service);
        return mapToDTO(service);
    }

    @Override
    @Transactional
    public ServiceDTO updateService(String firebaseUid, Long serviceId, UpdateServiceRequest request) {
        // Récupérer le service
        Service service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service", serviceId));

        // Vérifier que le service appartient à l'artisan connecté
        if (!service.getArtisan().getUser().getFirebaseUid().equals(firebaseUid)) {
            throw new RuntimeException("Vous n'êtes pas autorisé à modifier ce service");
        }

        // Mettre à jour les champs si fournis
        if (request.getTitle() != null && !request.getTitle().isEmpty()) {
            service.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            service.setDescription(request.getDescription());
        }
        if (request.getCategory() != null && !request.getCategory().isEmpty()) {
            service.setCategory(request.getCategory());
        }
        if (request.getCity() != null && !request.getCity().isEmpty()) {
            service.setCity(request.getCity());
        }
        if (request.getPriceType() != null) {
            service.setPriceType(request.getPriceType());
        }
        if (request.getPriceValue() != null) {
            service.setPriceValue(request.getPriceValue());
        }
        if (request.getActive() != null) {
            service.setActive(request.getActive());
        }

        service = serviceRepository.save(service);
        return mapToDTO(service);
    }

    @Override
    @Transactional
    public void deleteService(String firebaseUid, Long serviceId) {
        // Récupérer le service
        Service service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service", serviceId));

        // Vérifier que le service appartient à l'artisan connecté
        if (!service.getArtisan().getUser().getFirebaseUid().equals(firebaseUid)) {
            throw new RuntimeException("Vous n'êtes pas autorisé à supprimer ce service");
        }

        serviceRepository.delete(service);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceDTO> getMyServices(String firebaseUid) {
        // Récupérer le profil artisan de l'utilisateur
        ArtisanProfile artisanProfile = artisanRepository.findByUserFirebaseUid(firebaseUid)
                .orElseThrow(() -> new RuntimeException("Profil artisan non trouvé"));

        // Récupérer tous les services de l'artisan
        List<Service> services = serviceRepository.findByArtisanId(artisanProfile.getId());

        return services.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private ServiceDTO mapToDTO(Service service) {
        return ServiceDTO.builder()
                .id(service.getId())
                .title(service.getTitle())
                .description(service.getDescription())
                .priceType(service.getPriceType())
                .priceValue(service.getPriceValue())
                .active(service.getActive())
                .category(service.getCategory())
                .city(service.getCity())
                .createdAt(service.getCreatedAt())
                .artisan(ArtisanSummaryDTO.builder()
                        .id(service.getArtisan().getId())
                        .firstName(service.getArtisan().getUser().getFirstName())
                        .lastName(service.getArtisan().getUser().getLastName())
                        .photoUrl(service.getArtisan().getPhotoUrl())
                        .city(service.getArtisan().getCity())
                        .build())
                .build();
    }
}
